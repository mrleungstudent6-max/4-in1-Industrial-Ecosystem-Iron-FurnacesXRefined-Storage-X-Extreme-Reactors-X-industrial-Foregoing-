package industrialnexus.older.of;

import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;

public final class Vector3f_ {
    private Vector3f_() {}

    public static Vector3f make(Vector3f from) { return from.copy(); }

    public static Vector3f add(Vector3f v, float x, float y, float z) { v.add(x, y, z); return v; }

    public static Vector3f add(Vector3f v, Vector3f by) { v.add(by); return v; }

    public static Vector3f mul(Vector3f v, float by) { v.mul(by); return v; }

    public static Vector3f rotate(Vector3f v, Quaternion by) { v.transform(by); return v; }

    public static float x(Vector3f v) { return v.x(); }

    public static float y(Vector3f v) { return v.y(); }

    public static float z(Vector3f v) { return v.z(); }
}
