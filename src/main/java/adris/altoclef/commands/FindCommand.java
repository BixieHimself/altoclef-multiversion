package adris.altoclef.commands;

import adris.altoclef.AltoClef;
import adris.altoclef.commandsystem.ArgParser;
import adris.altoclef.commandsystem.Command;
import adris.altoclef.commandsystem.args.DynamicItemArg;
import adris.altoclef.commandsystem.exception.CommandException;
import adris.altoclef.multiversion.serverdata.DynamicCraftHints;
import adris.altoclef.multiversion.serverdata.DynamicItemResolver;

import java.util.ArrayList;
import java.util.List;

/**
 * @find：在运行期目录里按前缀/子串搜索 ID。
 *
 * 与 @resolve 的区别：resolve 给单个输入的权威解析结果（含歧义判定），find 给一批候选，
 * 用于"不写死物品"的探索式操作。候选全部来自运行期注册表、标签、配方产物与服务端补充表。
 *
 * 可选参数 kind：item / block / tag / output / server / all，默认 all；
 * 不传前缀时打印目录规模与索引诊断，不伪造空结果。
 */
public class FindCommand extends Command {

    private static final int MAX_ROWS = 40;

    public FindCommand() throws CommandException {
        super("find", "Search the runtime catalogue by prefix (no hardcoded item table)",
                new DynamicItemArg("prefix", ""),
                new adris.altoclef.commandsystem.args.StringArg("kind", "all"));
    }

    @Override
    protected void call(AltoClef mod, ArgParser parser) throws CommandException {
        String prefix = parser.get(String.class);
        String kind = parser.get(String.class);
        String p = prefix == null ? "" : prefix.trim().toLowerCase(java.util.Locale.ROOT);
        String k = kind == null ? "all" : kind.trim().toLowerCase(java.util.Locale.ROOT);
        if (p.isEmpty()) {
            mod.log("运行期目录: " + DynamicCraftHints.diagnose());
            mod.log("用法: @find <前缀> [item|block|tag|output|server|all]");
            finish();
            return;
        }
        List<String> rows = collect(k);
        List<String> hits = new ArrayList<>();
        for (String s : rows) {
            String low = s.toLowerCase(java.util.Locale.ROOT);
            if (low.startsWith(p) || low.startsWith("#" + p) || low.contains(p)) {
                hits.add(s);
            }
        }
        hits.sort(String::compareTo);
        if (hits.isEmpty()) {
            mod.log("无匹配（kind=" + k + "，前缀=" + prefix + "）；目录: " + DynamicCraftHints.diagnose());
            finish();
            return;
        }
        int shown = Math.min(hits.size(), MAX_ROWS);
        mod.log("命中 " + hits.size() + " 条，显示前 " + shown + " 条（kind=" + k + "）:");
        mod.log(String.join("  ", hits.subList(0, shown)));
        finish();
    }

    private List<String> collect(String kind) {
        List<String> out = new ArrayList<>();
        switch (kind) {
            case "item" -> out.addAll(adris.altoclef.multiversion.serverdata.DynamicCatalogue.itemIds());
            case "block" -> out.addAll(adris.altoclef.multiversion.serverdata.DynamicCatalogue.blockIds());
            case "tag" -> out.addAll(DynamicCraftHints.tagIds());
            case "output" -> out.addAll(DynamicCraftHints.knownOutputs());
            case "server" -> out.addAll(DynamicCraftHints.serverItemIds());
            default -> out.addAll(DynamicItemResolver.suggestions());
        }
        return out;
    }
}
