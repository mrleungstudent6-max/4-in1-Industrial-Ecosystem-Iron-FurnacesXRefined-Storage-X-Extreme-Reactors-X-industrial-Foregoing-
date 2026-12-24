package industrialnexus.older.of;

import com.mojang.math.Matrix3f;
import com.mojang.math.Vector3f;

public final class Matrix3f_ {
    private Matrix3f_() {}

    public static Matrix3f rotateX(Matrix3f m, float angle) { m.mul(Vector3f.XP.rotation(angle)); return m; }

    public static Matrix3f set(Matrix3f m, Matrix3f to) { m.load(to); return m; }

    public static Vector3f transform(Matrix3f m, Vector3f v) { v.transform(m); return v; }
}
