package industrialnexus.extremereactors.client;

import industrialnexus.storage.Nbt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import industrialnexus.extremereactors.block.DeviceBlock;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.client.gui.Font;
import industrialnexus.extremereactors.client.past.SubmitNodeCollector;
import industrialnexus.extremereactors.client.past.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import industrialnexus.extremereactors.client.past.BlockEntityRenderState;
import industrialnexus.extremereactors.client.past.CrumblingOverlay;
import industrialnexus.extremereactors.client.past.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Writes how full an energizer is on its status displays. */
final class StatusRenderer implements BlockEntityRenderer<PartEntity, StatusRenderer.State> {
    static final class State extends BlockEntityRenderState {
        CompoundTag shown = new CompoundTag();
        Direction facing = Direction.NORTH;
        boolean assembled;
    }

    private static final int LIGHT = 0xf000f0;
    /** Half the width of the screen and the space the text may use, in blocks. */
    private static final float SCREEN = 0.36f;
    private static final String KEY = "gui.bigreactors.rewrite.";

    private final Font font;

    StatusRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PartEntity entity, State state, float partial, Vec3 camera, @Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.shown = entity.shown();
        state.facing = entity.facing();
        state.assembled = entity.getBlockState().getValue(DeviceBlock.ASSEMBLED);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.assembled || !state.shown.contains("energy_capacity")) {
            return;
        }
        long energy = Nbt.getLongOr(state.shown, "energy", 0), capacity = Nbt.getLongOr(state.shown, "energy_capacity", 0);
        boolean active = Nbt.getBooleanOr(state.shown, "active", false);
        double fill = PartScreen.fraction(energy, capacity);
        pose.pushPose();
        pose.translate(0.5f, 0.5f, 0.5f);
        // Turn the south side of the block towards the outside.
        switch (state.facing) {
            case UP -> pose.mulPose(Axis.XP.rotationDegrees(-90));
            case DOWN -> pose.mulPose(Axis.XP.rotationDegrees(90));
            default -> pose.mulPose(Axis.YP.rotationDegrees(-state.facing.toYRot()));
        }
        pose.translate(0, 0, 0.5f);

        text(pose, collector, Component.translatable(KEY + (active ? "on" : "off")), 0.33f, 0.09f, active ? 0xff40ff40 : 0xff909090);
        text(pose, collector, Component.literal(PartScreen.percent(fill)), 0.22f, 0.16f, 0xffffffff);
        var white = Boxes.sprite(ResourceLocation.withDefaultNamespace("block/white_concrete"));
        float full = 2 * SCREEN * (float) fill;
        Boxes.submit(pose, collector, white, 0xff303840, LIGHT, true, -SCREEN, -0.03f, 0, SCREEN, 0.04f, 0.002f);
        Boxes.submit(pose, collector, white, 0xff20c040, LIGHT, true, -SCREEN, -0.03f, 0, -SCREEN + full, 0.04f, 0.004f);
        text(pose, collector, Component.literal(PartScreen.fe(energy) + " / " + PartScreen.fe(capacity)), -0.07f, 0.08f, 0xffe0e0e0);
        text(pose, collector, Component.translatable(KEY + "in", PartScreen.fe(Nbt.getLongOr(state.shown, "in", 0)) + "/t"), -0.17f, 0.08f, 0xff60c0ff);
        text(pose, collector, Component.translatable(KEY + "out", PartScreen.fe(Nbt.getLongOr(state.shown, "out", 0)) + "/t"), -0.27f, 0.08f, 0xffffb040);
        pose.popPose();
    }

    /** One centred line; made smaller when it does not fit. */
    private void text(PoseStack pose, SubmitNodeCollector collector, Component text, float top, float height, int color) {
        int width = font.width(text);
        float scale = Math.min(height / font.lineHeight, 2 * SCREEN / width);
        pose.pushPose();
        pose.translate(0, top, 0.006f);
        pose.scale(scale, -scale, scale);
        collector.submitText(pose, -width / 2f, 0, text.getVisualOrderText(), false, Font.DisplayMode.POLYGON_OFFSET, LIGHT, color, 0, 0);
        pose.popPose();
    }
}
