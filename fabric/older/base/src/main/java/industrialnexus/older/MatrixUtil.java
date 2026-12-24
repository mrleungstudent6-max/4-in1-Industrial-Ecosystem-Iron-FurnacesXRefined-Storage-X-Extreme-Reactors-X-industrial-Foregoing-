package industrialnexus.older;

import com.mojang.math.Matrix4f;

public final class MatrixUtil {
    private MatrixUtil() {}

    public static Matrix4f mulComponentWise(Matrix4f matrix, float by) {
        matrix.multiply(by);
        return matrix;
    }
}
