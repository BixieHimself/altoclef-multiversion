package adris.altoclef.trackers.blacklisting;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import adris.altoclef.multiversion.entity.EntityVer;

public class EntityLocateBlacklist extends AbstractObjectBlacklist<Entity> {
    @Override
    protected Vec3d getPos(Entity item) {
        return EntityVer.getPos(item);
    }
}
