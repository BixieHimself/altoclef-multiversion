package adris.altoclef.multiversion.community;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 搜索 API 形状：整合 Where Is It（LGPL-3.0-only）公开 API 面的设计。
 *
 * 其 README 的 API 段落列出：
 *  - 客户端：SearchRequestPopulator.EVENT（从屏幕得到正确判据）、
 *    OverlayStackBehavior.EVENT（覆盖层栈的特殊行为）、
 *    SearchInvoker.EVENT（客户端搜索发起者，"could be asking the server, or looking through
 *    a local cache"）、ShouldIgnoreKey.EVENT（搜索框聚焦时取消按键）；
 *  - 通用：NestedItemStackSearcher.EVENT（潜影盒/背包等嵌套容器）、
 *    BlockSearcher.EVENT（默认用 Fabric Transfer API 取方块内所有堆叠）、
 *    ConnectedBlocksGrabber（相连方块如箱子/抽屉）、criteria.Criterion + Criterion.Type 注册；
 *  - 纯服务端模式：没装客户端模组的玩家可用 /whereis 按物品/标签/附魔搜索，
 *    服务端用原版 display 实体把结果下发给裸客户端。
 *
 * 本仓已采用 SearchInvoker.EVENT + canSend + id=-1 通用通道（见 acquire/SearchInvoker）。
 * 本类把剩余 API 面固化为"能力清单 + 判据种类"，供结果回灌与后续扩展按名核对，
 * 不复制 LGPL 源码、不搬 Y 键与渲染。
 */
public final class SearchApiShape {

    public static final Set<String> CLIENT_EVENTS = Set.of(
            "SearchRequestPopulator.EVENT", "OverlayStackBehavior.EVENT",
            "SearchInvoker.EVENT", "ShouldIgnoreKey.EVENT");

    public static final Set<String> COMMON_EVENTS = Set.of(
            "NestedItemStackSearcher.EVENT", "BlockSearcher.EVENT",
            "ConnectedBlocksGrabber", "criteria.Criterion", "Criterion.Type");

    public static final List<String> CRITERIA = List.of(
            "item_id", "name", "item_tag", "fluid_contents",
            "enchantment", "potion_effect", "nbt", "custom");

    public static final String FALLBACK_COMMAND = "/whereis";
    public static final long COMMAND_ID = -1L;

    private SearchApiShape() {
    }

    /** 判据组合：Where Is It 支持"以上任意组合"，此处给出可判定的组合键。 */
    public static String criteriaKey(Set<String> selected) {
        StringBuilder sb = new StringBuilder();
        for (String c : CRITERIA) {
            if (selected != null && selected.contains(c)) {
                if (sb.length() > 0) sb.append('+');
                sb.append(c);
            }
        }
        return sb.length() == 0 ? "item_id" : sb.toString();
    }

    /** 嵌套容器判据：是否要递归搜索潜影盒/背包内部。 */
    public static boolean nestedSearchRequested(String criteriaKey) {
        return criteriaKey != null && criteriaKey.contains("nbt");
    }

    public static Map<String, Object> diagnose() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("clientEvents", CLIENT_EVENTS);
        m.put("commonEvents", COMMON_EVENTS);
        m.put("criteria", CRITERIA);
        m.put("serverFallbackCommand", FALLBACK_COMMAND);
        m.put("commandId", COMMAND_ID);
        return m;
    }
}
