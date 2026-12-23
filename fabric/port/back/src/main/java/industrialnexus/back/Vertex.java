package industrialnexus.back;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;

/**
 * A vertex whose parts may be named in any order, and need not all be named. Only when it ends does it go to the real consumer,
 * which wants the parts in the order of its format.
 */
public final class Vertex implements VertexConsumer {
    private final VertexConsumer to;
    private final double x, y, z;
    private int color = -1, overlay = net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, light = net.minecraft.client.renderer.LightTexture.FULL_BRIGHT;
    private float u, v, nx, ny = 1, nz;

    public Vertex(VertexConsumer to, double x, double y, double z) {
        this.to = to;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void finish() {
        to.vertex(x, y, z);
        if (to instanceof BufferBuilder builder) {
            for (VertexFormatElement element : builder.format.getElements()) part(element);
        } else {
            color();
            to.uv(u, v).overlayCoords(overlay).uv2(light).normal(nx, ny, nz);
        }
        to.endVertex();
    }

    private void color() { to.color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24); }

    private void part(VertexFormatElement element) {
        switch (element.getUsage()) {
            case COLOR -> color();
            case NORMAL -> to.normal(nx, ny, nz);
            case UV -> {
                if (element.getIndex() == 0) to.uv(u, v);
                else if (element.getIndex() == 1) to.overlayCoords(overlay);
                else to.uv2(light);
            }
            default -> {}
        }
    }

    public Vertex argb(int color) {
        this.color = color;
        return this;
    }

    public Vertex light(int light) {
        this.light = light;
        return this;
    }

    public Vertex overlay(int overlay) {
        this.overlay = overlay;
        return this;
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) { return new Vertex(to, x, y, z); }

    @Override
    public VertexConsumer color(int r, int g, int b, int a) { return argb((a & 255) << 24 | (r & 255) << 16 | (g & 255) << 8 | b & 255); }

    @Override
    public VertexConsumer uv(float u, float v) {
        this.u = u;
        this.v = v;
        return this;
    }

    @Override
    public VertexConsumer overlayCoords(int u, int v) { return overlay(u & 0xFFFF | v << 16); }

    @Override
    public VertexConsumer uv2(int u, int v) { return light(u & 0xFFFF | v << 16); }

    @Override
    public VertexConsumer normal(float x, float y, float z) {
        nx = x;
        ny = y;
        nz = z;
        return this;
    }

    @Override
    public void endVertex() { finish(); }

    @Override
    public void defaultColor(int r, int g, int b, int a) {}

    @Override
    public void unsetDefaultColor() {}
}
