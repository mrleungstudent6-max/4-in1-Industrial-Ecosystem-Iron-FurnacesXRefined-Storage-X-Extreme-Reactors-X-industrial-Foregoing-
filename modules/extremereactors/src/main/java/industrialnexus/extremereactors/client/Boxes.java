package industrialnexus.extremereactors.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

/** Draws boxes covered with a block texture that repeats every block. */
final class Boxes {
    private Boxes() {
    }

    static TextureAtlasSprite sprite(Identifier id) {
        return Minecraft.getInstance().getAtlasManager().get(new SpriteId(TextureAtlas.LOCATION_BLOCKS, id));
    }

    static void submit(PoseStack pose, SubmitNodeCollector collector, TextureAtlasSprite sprite, int argb, int light, boolean solid,
                       float x0, float y0, float z0, float x1, float y1, float z1) {
        if (x1 <= x0 || y1 <= y0 || z1 <= z0) {
            return;
        }
        var type = solid ? RenderTypes.entityCutout(TextureAtlas.LOCATION_BLOCKS) : RenderTypes.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
        collector.submitCustomGeometry(pose, type, (at, buffer) -> {
            for (Direction side : Direction.values()) {
                face(at, buffer, sprite, argb, light, side, new float[]{x0, y0, z0}, new float[]{x1, y1, z1});
            }
        });
    }

    private static void face(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, int argb, int light, Direction side,
                             float[] min, float[] max) {
        int axis = side.getAxis().ordinal();
        int u = axis == 0 ? 2 : 0;
        int v = axis == 1 ? 2 : 1;
        boolean positive = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        for (float a = min[u]; a < max[u] - 0.0001f; a = next(a, max[u])) {
            for (float b = min[v]; b < max[v] - 0.0001f; b = next(b, max[v])) {
                float a1 = next(a, max[u]), b1 = next(b, max[v]);
                float[][] corners = {{a, b}, {a, b1}, {a1, b1}, {a1, b}};
                // Keep the front of every face outside.
                boolean flip = positive != (axis == 2) ^ axis == 1;
                for (int i = 0; i < 4; i++) {
                    float[] corner = corners[flip ? 3 - i : i];
                    float[] at = new float[3];
                    at[axis] = positive ? max[axis] : min[axis];
                    at[u] = corner[0];
                    at[v] = corner[1];
                    buffer.addVertex(pose, at[0], at[1], at[2]).setColor(argb)
                            .setUv(sprite.getU(corner[0] - (float) Math.floor(a)), sprite.getV(1 - (corner[1] - (float) Math.floor(b))))
                            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                            .setNormal(pose, side.getStepX(), side.getStepY(), side.getStepZ());
                }
            }
        }
    }

    private static float next(float value, float max) {
        return Math.min(max, (float) Math.floor(value + 0.0001f) + 1);
    }
}
