package industrialnexus.older.of;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AABB_ {
    private AABB_() {}

    public static double distanceToSqr(AABB box, Vec3 to) {
        double x = Math.max(Math.max(box.minX - to.x, to.x - box.maxX), 0), y = Math.max(Math.max(box.minY - to.y, to.y - box.maxY), 0), z = Math.max(Math.max(box.minZ - to.z, to.z - box.maxZ), 0);
        return x * x + y * y + z * z;
    }
}
