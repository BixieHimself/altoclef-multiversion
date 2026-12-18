package adris.altoclef.commands;

import adris.altoclef.AltoClef;
import adris.altoclef.commandsystem.ArgParser;
import adris.altoclef.commandsystem.Command;
import adris.altoclef.commandsystem.args.StringArg;
import adris.altoclef.commandsystem.exception.CommandException;
import adris.altoclef.multiversion.serverdata.DynamicCatalogue;
import adris.altoclef.multiversion.serverdata.DynamicCraftHints;
import adris.altoclef.multiversion.serverdata.RuntimeCatalogueBridge;
import adris.altoclef.universal.facade.FacadeTypes.RecipeEntry;

import java.util.List;
import java.util.Locale;

/**
 * 动态目录查询命令：核心里第一个真正消费"不写死物品/方块/配方"数据的入口。
 *
 * 用法（单参数，冒号后允许再带命名空间，故只切第一个冒号）：
 *   @catalog                         目录摘要
 *   @catalog item:minecraft:iron_ingot   物品是否存在于运行时注册表/服务器补充表
 *   @catalog block:minecraft:stone       方块是否存在于运行时注册表
 *   @catalog tag:#minecraft:logs         标签成员
 *   @catalog recipe:minecraft:iron_ingot 该产物的配方条目
 *   @catalog ingredients:minecraft:iron_ingot  运行期目录里该产物的原料（含标签）
 *   @catalog tagof:minecraft:oak_log    该 ID 所属标签
 *   @catalog fallback:mod:custom_item   服务端专有物品的本地替代物
 *   @catalog diag                      字符串级索引诊断
 *
 * 数据全部来自 DynamicCatalogue（订阅核心事件总线上的四类动态事件），命令本身不含任何
 * 物品/方块/配方常量；未连接或事件未到达时如实显示上一代/空目录，不伪造结果。
 */
public class CatalogueCommand extends Command {

    public CatalogueCommand() {
        super("catalog", "Query the runtime item/block/tag/recipe catalogue",
                new StringArg("query", ""));
    }

    @Override
    protected void call(AltoClef mod, ArgParser parser) throws CommandException {
        String raw = parser.get(String.class);
        String query = raw == null ? "" : raw.trim();
        if (query.isEmpty()) {
            summary(mod);
            finish();
            return;
        }
        int sep = query.indexOf(':');
        String sub = (sep < 0 ? query : query.substring(0, sep)).toLowerCase(Locale.ROOT);
        String id = sep < 0 ? "" : query.substring(sep + 1);
        switch (sub) {
            case "summary" -> summary(mod);
            case "item" -> mod.log("item " + id + " = "
                    + (DynamicCatalogue.hasItem(id) ? "存在" : "不存在/尚未同步"));
            case "block" -> mod.log("block " + id + " = "
                    + (DynamicCatalogue.hasBlock(id) ? "存在" : "不存在/尚未同步"));
            case "tag" -> {
                List<String> members = DynamicCatalogue.members("item", id);
                mod.log("tag " + id + " 成员(" + members.size() + "): "
                        + (members.size() > 12 ? members.subList(0, 12) + " ..." : members));
            }
            case "recipe" -> {
                List<RecipeEntry> rows = DynamicCatalogue.recipesFor(id);
                if (rows.isEmpty()) {
                    mod.log("recipe " + id + " 无条目（来源=" + DynamicCatalogue.source() + "）");
                } else {
                    for (RecipeEntry e : rows) {
                        mod.log("recipe " + id + " -> " + (e.hasId() ? e.id() : "<无可信ID>")
                                + " 原料=" + e.ingredientIds());
                    }
                }
            }
            case "ingredients" -> {
                java.util.Set<String> ing = DynamicCraftHints.ingredientsFor(id);
                mod.log("ingredients " + id + " (" + ing.size() + "): " + ing);
            }
            case "tagof" -> {
                java.util.Set<String> tags = DynamicCraftHints.tagsOf(id);
                mod.log("tagof " + id + " (" + tags.size() + "): " + tags);
            }
            case "fallback" -> {
                String fb = DynamicCraftHints.fallbackFor(id);
                mod.log("fallback " + id + " = " + (fb == null ? "无替代物/非服务端专有" : fb));
            }
            case "serveronly" -> mod.log("serveronly " + id + " = "
                    + (DynamicCraftHints.isServerOnly(id) ? "是" : "否/尚未同步"));
            case "outputs" -> {
                java.util.Set<String> outs = DynamicCraftHints.knownOutputs();
                mod.log("已知产物 (" + outs.size() + "): "
                        + (outs.size() > 12 ? new java.util.ArrayList<>(outs).subList(0, 12) + " ..." : outs));
            }
            case "diag" -> {
                mod.log("字符串级索引: " + DynamicCraftHints.diagnose());
                mod.log("运行期采集: " + RuntimeCatalogueBridge.lastDiagnostics());
            }
            default -> summary(mod);
        }
        finish();
    }

    private void summary(AltoClef mod) {
        mod.log("动态目录: 来源=" + DynamicCatalogue.source()
                + " 可信ID=" + DynamicCatalogue.hasTrustedRecipeIds()
                + " 物品=" + DynamicCatalogue.itemIds().size()
                + " 方块=" + DynamicCatalogue.blockIds().size()
                + " 配方=" + DynamicCatalogue.recipes().size()
                + " generation=" + DynamicCatalogue.snapshot().generation());
    }
}
