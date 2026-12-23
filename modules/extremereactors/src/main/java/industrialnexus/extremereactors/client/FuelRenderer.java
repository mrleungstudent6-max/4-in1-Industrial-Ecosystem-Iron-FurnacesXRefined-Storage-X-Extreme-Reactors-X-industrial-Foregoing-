package industrialnexus.extremereactors.client;

import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.entity.ControlRodEntity;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Draws the fuel and the waste inside the fuel rods below a control rod. */
final class FuelRenderer implements BlockEntityRenderer<PartEntity> {
    private static final int GLOW = 0xf000f0;

    FuelRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(PartEntity entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        CompoundTag shown = entity.shown();
        Direction inward = entity.facing().getOpposite();
        int length = shown.getInt("length");
        float waste = shown.getInt("waste") / 10f, fuel = shown.getInt("fuel") / 10f;
        // Waste is at the bottom, or at the far end of a lying rod.
        float total = Math.min(length, waste + fuel);
        waste = Math.min(waste, total);
        boolean fromBottom = inward != Direction.UP;
        segment(inward, pose, buffers, length, fromBottom, 0, waste, shown.getInt("waste_color"));
        segment(inward, pose, buffers, length, fromBottom, waste, total, shown.getInt("fuel_color"));
    }

    /** @param from distance from the lower end of the rods */
    private static void segment(Direction inward, PoseStack pose, MultiBufferSource buffers, int length, boolean fromBottom, float from, float to, int color) {
        if (to <= from) {
            return;
        }
        // Distances from the control rod, which itself takes the first block.
        float near = fromBottom ? 1 + length - to : 1 + from;
        float far = fromBottom ? 1 + length - from : 1 + to;
        float[] min = {0.07f, 0.07f, 0.07f}, max = {0.93f, 0.93f, 0.93f};
        int axis = inward.getAxis().ordinal();
        if (inward.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            min[axis] = near;
            max[axis] = far;
        } else {
            min[axis] = 1 - far;
            max[axis] = 1 - near;
        }
        Boxes.draw(pose, buffers, Boxes.sprite(ExtremeReactors.id("fluid/fluid.fuelcolumn.still")), 0xff000000 | color, GLOW, true,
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
