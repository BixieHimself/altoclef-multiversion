package adris.altoclef.commands;

import adris.altoclef.AltoClef;
import adris.altoclef.commandsystem.ArgParser;
import adris.altoclef.commandsystem.Command;
import adris.altoclef.commandsystem.args.DynamicCountArg;
import adris.altoclef.commandsystem.args.DynamicItemArg;
import adris.altoclef.commandsystem.exception.CommandException;
import adris.altoclef.multiversion.acquire.AcquisitionPlan;
import adris.altoclef.multiversion.acquire.AcquisitionPlanner;
import adris.altoclef.multiversion.acquire.SourceResolver;

import java.util.Map;

/**
 * @acquire：<id> [数量] 的诊断别名，与 @get 同一套规划器，额外打印单 ID 的来源诊断。
 *
 * 便于验证羊毛场景：先看 @acquire minecraft:white_wool 1 展开出的配方树，
 * 再用 @acquire minecraft:black_wool 1 看实体掉落候选，最后用 @shelldiag 看结构证据。
 */
public class AcquireCommand extends Command {

    public AcquireCommand() throws CommandException {
        super("acquire", "Show the acquisition plan and per-source diagnostics for a runtime ID",
                new DynamicItemArg("id"),
                new DynamicCountArg("count", 1));
    }

    @Override
    protected void call(AltoClef mod, ArgParser parser) throws CommandException {
        String id = parser.get(String.class);
        int count = parser.get(Integer.class);
        AcquisitionPlanner planner = AcquisitionPlanner.get();
        if (planner == null) {
            mod.log("获取计划层未安装。");
            finish();
            return;
        }
        adris.altoclef.multiversion.serverdata.ServerDataCoreBridge.refreshPlayerPosition();
        boolean searchStarted = planner.requestSearch(id);
        AcquisitionPlan plan = planner.plan(id, count == 0 ? 1 : count);
        mod.log("搜索发起=" + searchStarted + " / " + planner.invoker().diagnose());
        for (String line : plan.render()) mod.log(line);
        try {
            Map<String, Object> diag = planner.sources().diagnose(id);
            mod.log("来源诊断: " + diag);
        } catch (Throwable t) {
            mod.log("来源诊断不可用: " + t.getClass().getSimpleName());
        }
        mod.log("规划器诊断: " + planner.diagnose());
        finish();
    }
}
