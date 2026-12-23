package industrialnexus.back.of;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import industrialnexus.back.Vertex;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class VertexConsumer_ {
    private VertexConsumer_() {}

    private static Vertex at(VertexConsumer c) { return (Vertex) c; }

    public static VertexConsumer addVertex(VertexConsumer c, float x, float y, float z) { return new Vertex(c, x, y, z); }

    public static VertexConsumer addVertex(VertexConsumer c, Matrix4f matrix, float x, float y, float z) {
        Vector3f p = matrix.transformPosition(x, y, z, new Vector3f());
        return new Vertex(c, p.x, p.y, p.z);
    }

    public static VertexConsumer addVertex(VertexConsumer c, PoseStack.Pose pose, float x, float y, float z) { return addVertex(c, pose.pose(), x, y, z); }

    public static VertexConsumer setColor(VertexConsumer c, float r, float g, float b, float a) { return at(c).color((int) (r * 255), (int) (g * 255), (int) (b * 255), (int) (a * 255)); }

    public static VertexConsumer setColor(VertexConsumer c, int argb) { return at(c).argb(argb); }

    public static VertexConsumer setColor(VertexConsumer c, int r, int g, int b, int a) { return at(c).color(r, g, b, a); }

    public static VertexConsumer setLight(VertexConsumer c, int light) { return at(c).light(light); }

    public static VertexConsumer setOverlay(VertexConsumer c, int overlay) { return at(c).overlay(overlay); }

    public static VertexConsumer setUv(VertexConsumer c, float u, float v) { return at(c).uv(u, v); }

    public static VertexConsumer setUv2(VertexConsumer c, int u, int v) { return at(c).uv2(u, v); }

    public static VertexConsumer setNormal(VertexConsumer c, float x, float y, float z) { return at(c).normal(x, y, z); }

    public static VertexConsumer setNormal(VertexConsumer c, PoseStack.Pose pose, float x, float y, float z) {
        Vector3f n = pose.normal().transform(new Vector3f(x, y, z));
        return at(c).normal(n.x, n.y, n.z);
    }

    /** Called where the module is done with a vertex. */
    public static void end(VertexConsumer c) { at(c).finish(); }
}
