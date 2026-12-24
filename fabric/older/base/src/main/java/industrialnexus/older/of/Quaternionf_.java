package industrialnexus.older.of;

import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;

public final class Quaternionf_ {
    private Quaternionf_() {}

    public static Quaternion make() { return Quaternion.ONE.copy(); }

    private static Quaternion set(Quaternion q, Quaternion to) { q.set(to.i(), to.j(), to.k(), to.r()); return q; }

    public static Quaternion rotationXYZ(Quaternion q, float x, float y, float z) { set(q, Quaternion.ONE); return rotateXYZ(q, x, y, z); }

    public static Quaternion rotateXYZ(Quaternion q, float x, float y, float z) {
        q.mul(Vector3f.XP.rotation(x));
        q.mul(Vector3f.YP.rotation(y));
        q.mul(Vector3f.ZP.rotation(z));
        return q;
    }

    public static Quaternion rotationY(Quaternion q, float angle) { return set(q, Vector3f.YP.rotation(angle)); }
}
