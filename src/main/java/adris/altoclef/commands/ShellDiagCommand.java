package adris.altoclef.commands;

import adris.altoclef.AltoClef;
import adris.altoclef.commandsystem.ArgParser;
import adris.altoclef.commandsystem.Command;
import adris.altoclef.commandsystem.exception.CommandException;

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
        finish();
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
