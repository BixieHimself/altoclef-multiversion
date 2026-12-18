package adris.altoclef.commands;

import adris.altoclef.AltoClef;
import adris.altoclef.commandsystem.ArgParser;
import adris.altoclef.commandsystem.Command;
import adris.altoclef.commandsystem.args.DynamicCountArg;
import adris.altoclef.commandsystem.args.DynamicItemArg;
import adris.altoclef.commandsystem.exception.CommandException;
import adris.altoclef.multiversion.acquire.AcquisitionPlan;
import adris.altoclef.multiversion.acquire.AcquisitionPlanner;

import java.util.List;

/**
 * 获得物品（大升级版）：ID + 可选数量，走运行期目录与配方表，不再查静态资源表。
 *
 * 用法：
 *   @get minecraft:white_wool            默认 1 个
 *   @get minecraft:white_wool 16         要 16 个
 *   @get white_wool                      短名由运行期目录解析
 *   @get #minecraft:wool 3               标签按成员展开（消歧结果会如实打印）
 *
 * 流程：DynamicItemResolver 解析 ID -> RecipeGraph 按运行期配方表递归展开原料 ->
 * SourceResolver 给每个叶子列出实体掉落/结构战利品/结构方块/世界采集候选 ->
 * StructureProvenanceGuard 判定能不能采结构本体方块 -> 打印计划树与可执行性。
 *
 * 当前阶段只产出计划并打印，不直接驱动 TaskCatalogue：任务层仍是 net.minecraft.item.Item
 * 对象体系，字符串 ID -> Item 的桥接尚未接通（见 @shelldiag 的诊断输出）。计划里
 * executable() 为假时明确打印原因，绝不假装已经去拿了。
 */
public class GetCommand extends Command {

    public GetCommand() throws CommandException {
        super("get", "Acquire an item/block by runtime ID: @get <id> [count]",
                new DynamicItemArg("id"),
                new DynamicCountArg("count", 1));
    }

    @Override
    protected void call(AltoClef mod, ArgParser parser) throws CommandException {
        String id = parser.get(String.class);
        int count = parser.get(Integer.class);
        AcquisitionPlanner planner = AcquisitionPlanner.get();
        if (planner == null) {
            mod.log("获取计划层未安装（分片启动链未完成），无法生成计划。");
            finish();
            return;
        }
        // 按 ID 发起一次"世界里哪里有这个东西"的搜索：服务端有下发通道就走服务端扫描，
        // 没有就走本地容器快照；结果经统一事件回灌来源排序，再生成计划。
        adris.altoclef.multiversion.serverdata.ServerDataCoreBridge.refreshPlayerPosition();
        boolean searchStarted = planner.requestSearch(id);
        AcquisitionPlan plan = planner.plan(id, count == 0 ? 1 : count);
        mod.log("搜索发起=" + searchStarted + " / 服务端下发通道="
                + planner.invoker().serverChannelAvailable());
        List<String> lines = plan.render();
        if (lines.isEmpty()) {
            mod.log("计划为空（输入为空或目录异常）。");
            finish();
            return;
        }
        for (String line : lines) {
            mod.log(line);
        }
        mod.log("计划摘要: " + plan.summary());
        for (String w : plan.warnings()) {
            mod.log("警告: " + w);
        }
        if (!plan.root().executable()) {
            mod.log("当前不可执行：来源证据不足、目录未同步或结构采集 provenance 未通过。"
                    + "可用 @shelldiag / @catalog diag 查看细节。");
        } else {
            mod.log("计划可执行；任务执行桥接（字符串 ID -> Item）待接入。");
        }
        finish();
    }
}
