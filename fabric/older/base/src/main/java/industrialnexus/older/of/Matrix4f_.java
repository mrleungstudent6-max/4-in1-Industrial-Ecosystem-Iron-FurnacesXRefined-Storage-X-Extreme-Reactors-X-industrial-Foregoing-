package industrialnexus.older.of;

import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;

public final class Matrix4f_ {
    private Matrix4f_() {}

    public static Matrix4f make() {
        Matrix4f m = new Matrix4f();
        m.setIdentity();
        return m;
    }

    public static Matrix4f rotationXYZ(Matrix4f m, float x, float y, float z) {
        m.setIdentity();
        m.multiply(Vector3f.XP.rotation(x));
        m.multiply(Vector3f.YP.rotation(y));
        m.multiply(Vector3f.ZP.rotation(z));
        return m;
    }

    public static Matrix4f scale(Matrix4f m, float x, float y, float z) { m.multiply(Matrix4f.createScaleMatrix(x, y, z)); return m; }

    public static Matrix4f set(Matrix4f m, Matrix4f to) { m.load(to); return m; }

    public static Vector4f transform(Matrix4f m, Vector4f v) { v.transform(m); return v; }

    public static Vector3f transformPosition(Matrix4f m, float x, float y, float z, Vector3f into) {
        Vector4f v = new Vector4f(x, y, z, 1);
        v.transform(m);
        into.set(v.x(), v.y(), v.z());
        return into;
    }
}
