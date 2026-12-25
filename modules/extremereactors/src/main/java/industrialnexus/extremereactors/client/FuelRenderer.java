package industrialnexus.extremereactors.client;

import industrialnexus.storage.Nbt;
import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.entity.ControlRodEntity;
import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.client.past.SubmitNodeCollector;
import industrialnexus.extremereactors.client.past.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import industrialnexus.extremereactors.client.past.BlockEntityRenderState;
import industrialnexus.extremereactors.client.past.CrumblingOverlay;
import industrialnexus.extremereactors.client.past.CameraRenderState;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Draws the fuel and the waste inside the fuel rods below a control rod. */
final class FuelRenderer implements BlockEntityRenderer<PartEntity, FuelRenderer.State> {
    static final class State extends BlockEntityRenderState {
        CompoundTag shown = new CompoundTag();
        Direction inward = Direction.DOWN;
    }

    private static final int GLOW = 0xf000f0;

    FuelRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PartEntity entity, State state, float partial, Vec3 camera, @Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.shown = entity.shown();
        state.inward = entity.facing().getOpposite();
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        int length = Nbt.getIntOr(state.shown, "length", 0);
        float waste = Nbt.getIntOr(state.shown, "waste", 0) / 10f, fuel = Nbt.getIntOr(state.shown, "fuel", 0) / 10f;
        // Waste is at the bottom, or at the far end of a lying rod.
        float total = Math.min(length, waste + fuel);
        waste = Math.min(waste, total);
        boolean fromBottom = state.inward != Direction.UP;
        segment(state, pose, collector, length, fromBottom, 0, waste, Nbt.getIntOr(state.shown, "waste_color", 0));
        segment(state, pose, collector, length, fromBottom, waste, total, Nbt.getIntOr(state.shown, "fuel_color", 0));
    }

    /** @param from distance from the lower end of the rods */
    private static void segment(State state, PoseStack pose, SubmitNodeCollector collector, int length, boolean fromBottom, float from, float to, int color) {
        if (to <= from) {
            return;
        }
        // Distances from the control rod, which itself takes the first block.
        float near = fromBottom ? 1 + length - to : 1 + from;
        float far = fromBottom ? 1 + length - from : 1 + to;
        float[] min = {0.07f, 0.07f, 0.07f}, max = {0.93f, 0.93f, 0.93f};
        int axis = state.inward.getAxis().ordinal();
        if (state.inward.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            min[axis] = near;
            max[axis] = far;
        } else {
            min[axis] = 1 - far;
            max[axis] = 1 - near;
        }
        Boxes.submit(pose, collector, Boxes.sprite(ExtremeReactors.id("fluid/fluid.fuelcolumn.still")), 0xff000000 | color, GLOW, true,
                min[0], min[1], min[2], max[0], max[1], max[2]);
    }

    @Override
    public AABB getRenderBoundingBox(PartEntity entity) {
        return entity instanceof ControlRodEntity rod ? rod.column() : new AABB(entity.getBlockPos());
    }

    @Override
    public boolean shouldRenderOffScreen(PartEntity entity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
