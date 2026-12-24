package industrialnexus.older.of;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public final class BlockPos_ {
    private BlockPos_() {}

    public static Vec3 getCenter(BlockPos pos) { return Vec3.atCenterOf(pos); }

    public static BlockPos containing(double x, double y, double z) { return new BlockPos(x, y, z); }
}
