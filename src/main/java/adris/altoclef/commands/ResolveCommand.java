package adris.altoclef.commands;

import adris.altoclef.AltoClef;
import adris.altoclef.commandsystem.ArgParser;
import adris.altoclef.commandsystem.Command;
import adris.altoclef.commandsystem.args.DynamicItemArg;
import adris.altoclef.commandsystem.args.ListArg;
import adris.altoclef.commandsystem.exception.CommandException;
import adris.altoclef.multiversion.serverdata.DynamicItemResolver;

import java.util.List;
import java.util.Map;

/**
 * @resolve：把用户输入的名称解析成运行期目录里的规范化 ID。
 *
 * 核心业务层第一个真正使用运行期目录做"名称 -> ID"的入口：候选来自注册表/标签/配方快照，
 * 不含任何写死的物品别名表。支持单个 ID、标签（#logs）、短名（iron_ingot）、
 * 方括号多值（[iron_ingot, oak_log]），由 ListArg + DynamicItemArg 提供动态 tab 补全。
 *
 * 歧义（AMBIGUOUS）、目录未同步（NOT_SYNCED）、服务端专有（SERVER_ONLY）都如实打印状态与
 * 候选，不悄悄挑第一个、不伪造 ID。
 */
public class ResolveCommand extends Command {

    public ResolveCommand() throws CommandException {
        super("resolve", "Resolve names against the runtime item/block/tag catalogue",
                new ListArg<>(new DynamicItemArg("id"), "ids"));
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void call(AltoClef mod, ArgParser parser) throws CommandException {
        List<String> inputs = parser.get(List.class);
        if (inputs == null || inputs.isEmpty()) {
            mod.log("用法: @resolve <id|#tag|短名> 或 @resolve [a, b, c]");
            finish();
            return;
        }
        Map<String, DynamicItemResolver.Resolution> results = DynamicItemResolver.resolveAll(inputs);
        for (Map.Entry<String, DynamicItemResolver.Resolution> e : results.entrySet()) {
            DynamicItemResolver.Resolution r = e.getValue();
            mod.log(e.getKey() + " => " + r);
            if (r.status == DynamicItemResolver.Status.AMBIGUOUS && !r.candidates.isEmpty()) {
                mod.log("  候选: " + r.candidates);
            }
            if (r.status == DynamicItemResolver.Status.TAG && !r.candidates.isEmpty()) {
                mod.log("  成员: " + r.candidates);
            }
        }
        finish();
    }
}
