package adris.altoclef.multiversion.acquire;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * 搜索发起层：解决「数据只在服务端、且只在服务端下发时客户端才拿得到，客户端如何依然可用」。
 *
 * 机制参考 JackFred2/WhereIsIt（LGPL-3.0-only）的 SearchInvoker.EVENT / SearchInvokerDefaults /
 * ClientboundResultsPacket / OnResult，并按要求"采用其核心代码"的设计部分：
 *  1) 多发起者数组式链：每个 Invoker 依次尝试，返回值语义是「请求是否成功发起」，
 *     不是「是否找到东西」；任一成功即停止追问「服务端没装怎么办」；
 *  2) canSend 能力探测：服务端能收自定义 payload 才走服务端扫描，否则走本地快照缓存；
 *  3) 请求/响应配对：AtomicLong 请求 id + ConcurrentMap&lt;id, Consumer&gt;，
 *     10 秒定时清理，防止请求堆积与跨服串结果；
 *  4) 保留 id=-1 的通用通道（对应 /whereis 式服务端下发），没有配对 consumer 时
 *     走统一结果事件，而不是丢弃；
 *  5) OnResult 统一结果事件：无论结果来自服务端下发还是本地缓存，都进入同一条消费链。
 *
 * 本实现为独立重写的纯 JDK 版本，未复制其源码（本项目 MIT，与其 LGPL-3.0-only 不兼容），
 * 也不引用任何 MC / Fabric 类：canSend 与 payload 收发由分片的反射网络桥调用
 * setServerChannelAvailable / newRequestId / onServerResults 驱动。
 */
public final class SearchInvoker {

    /** 通用服务端下发通道：没有配对请求 id 时的结果走统一结果事件。 */
    public static final long COMMAND_ID = -1L;
    public static final long CLEANUP_DELAY_MS = 10_000L;

    @FunctionalInterface
    public interface Invoker {
        /**
         * 发起一次搜索。
         *
         * @return 请求是否成功发起；即使最终一个都没找到，只要发起了就返回 true。
         */
        boolean search(SearchRequest request, Consumer<Collection<SearchResult>> results);
    }

    @FunctionalInterface
    public interface ResultListener {
        void onResults(Collection<SearchResult> results);
    }

    // 注册极少、读取极多：CopyOnWrite 让 doSearch/fireResults 不再每次复制整个列表
    private final List<Invoker> invokers = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final List<ResultListener> listeners = new java.util.concurrent.CopyOnWriteArrayList<>();
    private final AtomicLong packetCounter = new AtomicLong(0);
    private final ConcurrentMap<Long, Consumer<Collection<SearchResult>>> pending = new ConcurrentHashMap<>();
    private final Timer cleanup = new Timer("AltoClef SearchInvoker Cleanup", true);
    private volatile boolean serverChannelAvailable;
    private volatile long searches;
    private volatile long started;
    private volatile long unpaired;
    private volatile long lastResults;

    public SearchInvoker() {
    }

    public void registerInvoker(Invoker invoker) {
        if (invoker != null) invokers.add(invoker);
    }

    public void registerResultListener(ResultListener listener) {
        if (listener != null) listeners.add(listener);
    }

    /** 由反射网络桥用 canSend 结果设置；false 时只剩本地缓存一条路。 */
    public void setServerChannelAvailable(boolean available) {
        this.serverChannelAvailable = available;
    }

    public boolean serverChannelAvailable() {
        return serverChannelAvailable;
    }

    /**
     * 与 WhereIsIt 的 EVENT 合成器同语义：依次尝试所有发起者，任一发起成功即 true。
     * 结果一律先进 onResults 统一事件，再交给本次请求的 consumer。
     */
    public boolean doSearch(SearchRequest request, Consumer<Collection<SearchResult>> consumer) {
        searches++;
        boolean anyStarted = false;
        Consumer<Collection<SearchResult>> wrapped = results -> {
            fireResults(results);
            if (consumer != null) {
                try {
                    consumer.accept(results);
                } catch (Throwable ignored) {
                    // 单个消费方失败不影响其他消费方与结果分发
                }
            }
        };
        for (Invoker invoker : snapshot(invokers)) {
            try {
                anyStarted |= invoker.search(request, wrapped);
            } catch (Throwable ignored) {
                // 某个发起者崩了就当它没发起，继续下一个
            }
        }
        if (anyStarted) started++;
        return anyStarted;
    }

    /** 分配请求 id 并挂上超时清理；对应 SearchInvokerDefaults.packetCounter + consumerCleanupTimer。 */
    public long newRequestId(Consumer<Collection<SearchResult>> consumer) {
        long id = packetCounter.incrementAndGet();
        if (consumer != null) pending.put(id, consumer);
        cleanup.schedule(removePending(id), CLEANUP_DELAY_MS);
        return id;
    }

    private TimerTask removePending(long id) {
        return new TimerTask() {
            @Override
            public void run() {
                pending.remove(id);
            }
        };
    }

    /**
     * 服务端回包入口：按请求 id 找回 consumer，或走通用通道的统一结果事件。
     * 对应 ClientboundResultsPacket 的 WHEREIS_COMMAND_ID 分支与 consumers.remove(packet.id())。
     */
    public void onServerResults(long id, Collection<SearchResult> results, SearchRequest request) {
        Collection<SearchResult> safe = results == null ? List.of() : List.copyOf(results);
        lastResults += safe.size();
        if (id == COMMAND_ID) {
            unpaired++;
            fireResults(safe);
            return;
        }
        Consumer<Collection<SearchResult>> consumer = pending.remove(id);
        if (consumer == null) {
            unpaired++;
            fireResults(safe);
            return;
        }
        try {
            consumer.accept(safe);
        } catch (Throwable ignored) {
            fireResults(safe);
        }
    }

    private void fireResults(Collection<SearchResult> results) {
        if (results == null || results.isEmpty()) return;
        for (ResultListener l : snapshot(listeners)) {
            try {
                l.onResults(results);
            } catch (Throwable ignored) {
                // 单个监听者失败不影响其他
            }
        }
    }

    private static <T> List<T> snapshot(List<T> src) {
        return src;
    }

    /** 断线：清空待配对请求，能力位复位（下个服要重新 canSend 探测），不动快照缓存的归属。 */
    public void onDisconnect() {
        pending.clear();
        serverChannelAvailable = false;
    }

    public Map<String, Object> diagnose() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("invokers", invokers.size());
        out.put("listeners", listeners.size());
        out.put("pending", pending.size());
        out.put("serverChannelAvailable", serverChannelAvailable);
        out.put("searches", searches);
        out.put("started", started);
        out.put("unpairedResults", unpaired);
        out.put("lastResultCount", lastResults);
        return out;
    }
}
