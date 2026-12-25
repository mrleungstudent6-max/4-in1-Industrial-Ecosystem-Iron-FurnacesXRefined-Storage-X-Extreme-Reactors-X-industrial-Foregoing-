// Written for Industrial Nexus (2026-12).
package industrialnexus.extremereactors.client.past;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.FormattedCharSequence;

/** Draws at once what later versions of Minecraft collect first. */
public record SubmitNodeCollector(MultiBufferSource buffers) {
    /** Draws with any render type. */
    @FunctionalInterface
    public interface CustomGeometryRenderer {
        void render(PoseStack.Pose pose, VertexConsumer buffer);
    }

    /** Things of a higher order are drawn later, which is what happens anyway. */
    public SubmitNodeCollector order(int order) {
        return this;
    }

    public void submitCustomGeometry(PoseStack pose, RenderType type, CustomGeometryRenderer renderer) {
        renderer.render(pose.last(), buffers.getBuffer(type));
    }

    public void submitModel(Model model, PoseStack pose, RenderType type, int light, int overlay) {
        model.renderToBuffer(pose, buffers.getBuffer(type), light, overlay);
    }

    public void submitBlockModel(PoseStack pose, RenderType type, BakedModel model, float red, float green, float blue, int light, int overlay, int outline) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(type), null, model, red, green, blue, light, overlay);
    }

    public void submitMovingBlock(PoseStack pose, MovingBlockRenderState block) {
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(block.blockState, pose, buffers, LevelRenderer.getLightColor(block.level, block.blockPos),
                OverlayTexture.NO_OVERLAY);
    }

    public void submitItem(ItemStackRenderState item, PoseStack pose, int light, int overlay) {
        item.render(pose, buffers, light, overlay);
    }

    public void submitText(PoseStack pose, float x, float y, FormattedCharSequence text, boolean shadow, Font.DisplayMode mode, int light, int color, int background, int outline) {
        Minecraft.getInstance().font.drawInBatch(text, x, y, color, shadow, pose.last().pose(), buffers, mode, background, light);
    }
}
