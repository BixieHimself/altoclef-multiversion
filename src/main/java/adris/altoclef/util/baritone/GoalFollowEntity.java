package adris.altoclef.util.baritone;

import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import adris.altoclef.multiversion.entity.EntityVer;

public class GoalFollowEntity implements Goal {

    private final Entity entity;
    private final double closeEnoughDistance;

    public GoalFollowEntity(Entity entity, double closeEnoughDistance) {
        this.entity = entity;
        this.closeEnoughDistance = closeEnoughDistance;
    }

    @Override
    public boolean isInGoal(int x, int y, int z) {
        BlockPos p = new BlockPos(x, y, z);
        return entity.getBlockPos().equals(p) || p.isWithinDistance(EntityVer.getPos(entity), closeEnoughDistance);
    }

    @Override
    public double heuristic(int x, int y, int z) {
        //synchronized (BaritoneHelper.MINECRAFT_LOCK) {
        double xDiff = x - EntityVer.getPos(entity).getX();
        int yDiff = y - entity.getBlockPos().getY();
        double zDiff = z - EntityVer.getPos(entity).getZ();
        return GoalBlock.calculate(xDiff, yDiff, zDiff);
        //}
    }
}
