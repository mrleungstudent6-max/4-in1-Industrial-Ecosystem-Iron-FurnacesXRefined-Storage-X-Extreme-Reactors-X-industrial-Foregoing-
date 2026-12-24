package industrialnexus.older.of;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Quaternion;
import industrialnexus.older.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public final class InventoryScreen_ {
    private InventoryScreen_() {}

    /** Someone who stands there in the pose that the caller made. */
    public static void renderEntityInInventory(GuiGraphics graphics, int x, int y, int scale, Quaternion turn, @Nullable Quaternion camera, LivingEntity entity) {
        PoseStack view = RenderSystem.getModelViewStack();
        view.pushPose();
        view.mulPoseMatrix(graphics.pose().last().pose());
        view.translate(x, y, 50);
        view.scale(1, 1, -1);
        RenderSystem.applyModelViewMatrix();
        PoseStack pose = new PoseStack();
        pose.scale(scale, scale, scale);
        pose.mulPose(turn);
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher renderers = Minecraft.getInstance().getEntityRenderDispatcher();
        if (camera != null) {
            Quaternion back = camera.copy();
            back.conj();
            renderers.overrideCameraOrientation(back);
        }
        renderers.setRenderShadow(false);
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        RenderSystem.runAsFancy(() -> renderers.render(entity, 0, 0, 0, 0, 1, pose, buffers, 0xF000F0));
        buffers.endBatch();
        renderers.setRenderShadow(true);
        view.popPose();
        RenderSystem.applyModelViewMatrix();
        Lighting.setupFor3DItems();
    }
}
