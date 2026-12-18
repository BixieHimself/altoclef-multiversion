package adris.altoclef.commands;

import adris.altoclef.AltoClef;
import adris.altoclef.commandsystem.ArgParser;
import adris.altoclef.commandsystem.Command;
import adris.altoclef.commandsystem.exception.CommandException;
import adris.altoclef.multiversion.serverdata.RuntimeCatalogueBridge;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * 通用壳诊断命令（@shelldiag）。
 *
 * 核心代码运行在分片 ClassLoader 里，不能直接引用壳的 UniversalEntrypoint（会 ClassCastException），
 * 因此按字符串反射调用壳的诊断出口，把版本探测、mixin 族绑定、门面注册、运行期名字解析的
 * 命中/未命中一次性打进聊天，避免逐轮靠编译报错或翻几千行日志反推符号差异。
 *
 * 壳未装载（例如旧单片形态）时如实提示，不伪造诊断内容。
 */
public class ShellDiagCommand extends Command {

    private static final String SHELL = "adris.altoclef.universal.UniversalEntrypoint";

    public ShellDiagCommand() {
        super("shelldiag", "Dump universal shell / adapter / reflection diagnostics");
    }

    @Override
    protected void call(AltoClef mod, ArgParser parser) throws CommandException {
        try {
            Class<?> c = Class.forName(SHELL, true, ShellDiagCommand.class.getClassLoader());
            Method diag = c.getMethod("diagnose");
            Object text = diag.invoke(null);
            mod.log("== 通用壳 ==\n" + text);
            Method extra = c.getMethod("reflectionDiagnostics");
            Object raw = extra.invoke(null);
            if (raw instanceof Map<?, ?> m) {
                mod.log("运行期名字解析: " + summarize(m.get("names")));
                mod.log("门面: " + m.get("facade"));
            }
        } catch (ClassNotFoundException e) {
            mod.log("通用壳未装载（当前为单片/开发态），无壳诊断可输出。");
        } catch (Throwable t) {
            mod.log("壳诊断失败: " + t.getClass().getSimpleName()
                    + (t.getMessage() == null ? "" : " " + t.getMessage()));
        }
        try {
            Map<String, Object> cat = RuntimeCatalogueBridge.lastDiagnostics();
            if (cat.isEmpty()) {
                mod.log("运行期目录尚未采集（启动期采集失败或未进服）。");
            } else {
                mod.log("运行期目录: kinds=" + cat.get("kinds")
                        + " recipes=" + cat.get("recipes")
                        + " tagKinds=" + cat.get("tagKinds")
                        + " serverItemIds=" + cat.get("serverItemIds")
                        + " fallbacks=" + cat.get("itemFallback"));
                mod.log("注册表探测: " + brief(cat.get("registryDiagnostics"))
                        + " 标签探测: " + brief(cat.get("tagDiagnostics"))
                        + " 配方探测: " + brief(cat.get("recipeDiagnostics")));
            }
        } catch (Throwable t) {
            mod.log("运行期目录诊断不可用: " + t.getClass().getSimpleName());
        }
        finish();
    }

    /** 子诊断可能含长列表，只取计数/持有者/原因等短键，避免刷屏。 */
    private String brief(Object raw) {
        if (!(raw instanceof Map<?, ?> m)) return String.valueOf(raw);
        StringBuilder sb = new StringBuilder();
        for (String key : new String[]{"holder", "client", "owner", "reason", "method", "error", "usedAccessor@Minecraft"}) {
            Object v = m.get(key);
            if (v != null) sb.append(key).append('=').append(v).append(' ');
        }
        for (Map.Entry<?, ?> e : m.entrySet()) {
            if (e.getKey() instanceof String k && (k.startsWith("count@") || k.startsWith("missing@"))) {
                sb.append(k).append('=').append(e.getValue()).append(' ');
            }
        }
        return sb.length() == 0 ? "{}" : sb.toString().trim();
    }

    /** names 诊断可能含长列表，只取计数与最近未命中，避免刷屏。 */
    private String summarize(Object raw) {
        if (!(raw instanceof Map<?, ?> m)) {
            return String.valueOf(raw);
        }
        return "已解析类=" + m.get("resolvedClasses")
                + " 未命中=" + m.get("missCount")
                + " 最近=" + m.get("recentMisses");
    }
}
