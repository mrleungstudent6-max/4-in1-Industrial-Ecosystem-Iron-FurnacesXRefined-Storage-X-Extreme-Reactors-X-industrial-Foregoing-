package industrialnexus.extremereactors.client;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import industrialnexus.extremereactors.block.DeviceBlock;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Writes how full an energizer is on its status displays. */
final class StatusRenderer implements BlockEntityRenderer<PartEntity> {
    private static final int LIGHT = 0xf000f0;
    /** Half the width of the screen and the space the text may use, in blocks. */
    private static final float SCREEN = 0.36f;
    private static final String KEY = "gui.bigreactors.rewrite.";

    private final Font font;

    StatusRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public void render(PartEntity entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CompoundTag shown = entity.shown();
        Direction facing = entity.facing();
        if (!entity.getBlockState().getValue(DeviceBlock.ASSEMBLED) || !shown.contains("energy_capacity")) {
            return;
        }
        long energy = shown.getLong("energy"), capacity = shown.getLong("energy_capacity");
        boolean active = shown.getBoolean("active");
        double fill = PartScreen.fraction(energy, capacity);
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0.5f);
        // Turn the south side of the block towards the outside.
        switch (facing) {
            case UP -> pose.mulPose(Axis.XP.rotationDegrees(-90));
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(90));
            default -> pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        }
        pose.translate(0, 0, 0.5f);

        text(pose, buffers, Component.translatable(KEY + (active ? "on" : "off")), 0.33f, 0.09f, active ? 0xff40ff40 : 0xff909090);
        text(pose, buffers, Component.literal(PartScreen.percent(fill)), 0.22f, 0.16f, 0xffffffff);
        var white = Boxes.sprite(ResourceLocation.withDefaultNamespace("block/white_concrete"));
        float full = 2 * SCREEN * (float) fill;
        Boxes.draw(pose, buffers, white, 0xff303840, LIGHT, true, -SCREEN, -0.03f, 0, SCREEN, 0.04f, 0.002f);
        Boxes.draw(pose, buffers, white, 0xff20c040, LIGHT, true, -SCREEN, -0.03f, 0, -SCREEN + full, 0.04f, 0.004f);
        text(pose, buffers, Component.literal(PartScreen.fe(energy) + " / " + PartScreen.fe(capacity)), -0.07f, 0.08f, 0xffe0e0e0);
        text(pose, buffers, Component.translatable(KEY + "in", PartScreen.fe(shown.getLong("in")) + "/t"), -0.17f, 0.08f, 0xff60c0ff);
        text(pose, buffers, Component.translatable(KEY + "out", PartScreen.fe(shown.getLong("out")) + "/t"), -0.27f, 0.08f, 0xffffb040);
        pose.popPose();
    }

    /** One centred line; made smaller when it does not fit. */
    private void text(PoseStack pose, MultiBufferSource buffers, Component text, float top, float height, int color) {
        int width = font.width(text);
        float scale = Math.min(height / font.lineHeight, 2 * SCREEN / width);
        pose.pushPose();
        pose.translate(0, top, 0.006f);
        pose.scale(scale, -scale, scale);
        font.drawInBatch(text.getVisualOrderText(), -width / 2f, 0, color, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, LIGHT);
        pose.popPose();
    }
}
