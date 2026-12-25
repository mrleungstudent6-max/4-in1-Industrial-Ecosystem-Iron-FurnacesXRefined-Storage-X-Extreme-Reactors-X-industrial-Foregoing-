package industrialnexus.extremereactors.client;

import industrialnexus.storage.Nbt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.block.InnerBlock;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import industrialnexus.extremereactors.client.past.SubmitNodeCollector;
import industrialnexus.extremereactors.client.past.MovingBlockRenderState;
import industrialnexus.extremereactors.client.past.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import industrialnexus.extremereactors.client.past.BlockEntityRenderState;
import industrialnexus.extremereactors.client.past.CrumblingOverlay;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import industrialnexus.extremereactors.client.past.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Draws the turning rotor for a rotor bearing, and the item being made for a reprocessor's collector. */
final class InsideRenderer implements BlockEntityRenderer<PartEntity, InsideRenderer.State> {
    static final class State extends BlockEntityRenderState {
        List<MovingBlockRenderState> rotor = List.of();
        Direction axis = Direction.UP;
        float angle;
        final ItemStackRenderState item = new ItemStackRenderState();
        float size;
    }

    /** What is remembered about a rotor between frames. */
    private static final class Spin {
        List<MovingBlockRenderState> rotor = List.of();
        long scanned = -1000;
        double lastTime;
        float angle;
    }

    /** Degrees per tick above which a rotor would seem to stand still or turn backwards. */
    private static final float FASTEST = 37;

    private final Map<PartEntity, Spin> spins = new WeakHashMap<>();
    private final ItemModelResolver items;

    InsideRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemModelResolver();
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(PartEntity entity, State state, float partial, Vec3 camera, @Nullable CrumblingOverlay crumbling) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partial, camera, crumbling);
        state.rotor = List.of();
        state.item.clear();
        if (!(entity.getLevel() instanceof ClientLevel level)) {
            return;
        }
        double time = level.getGameTime() + partial;
        if (entity.type() == PartType.BEARING && Nbt.getBooleanOr(entity.shown(), "visible", false)) {
            Spin spin = spins.computeIfAbsent(entity, e -> new Spin());
            if (level.getGameTime() - spin.scanned > 20 || level.getGameTime() < spin.scanned) {
                spin.scanned = level.getGameTime();
                spin.rotor = scan(entity, level);
            }
            float speed = Math.min(FASTEST, Nbt.getIntOr(entity.shown(), "rpm", 0) * 0.3f);
            spin.angle = (float) ((spin.angle + speed * Math.clamp(time - spin.lastTime, 0, 5)) % 360);
            spin.lastTime = time;
            state.rotor = spin.rotor;
            state.angle = spin.angle;
            state.axis = entity.facing().getOpposite();
        } else if (entity.type() == PartType.COLLECTOR) {
            industrialnexus.storage.Nbt.getString(entity.shown(), "item").ifPresent(id -> {
                ItemStack stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(ResourceLocation.parse(id)));
                items.updateForTopItem(state.item, stack, ItemDisplayContext.FIXED, false, level, null, 0);
                state.angle = (float) (time * 4 % 360);
                state.size = 0.4f + Nbt.getIntOr(entity.shown(), "progress", 0) * 0.06f;
            });
        }
    }

    private static List<MovingBlockRenderState> scan(PartEntity bearing, ClientLevel level) {
        Direction direction = bearing.facing().getOpposite();
        int length = Nbt.getIntOr(bearing.shown(), "length", 0), reach = Nbt.getIntOr(bearing.shown(), "reach", 0);
        List<MovingBlockRenderState> found = new ArrayList<>();
        for (int distance = 1; distance <= length; distance++) {
            BlockPos shaft = bearing.getBlockPos().relative(direction, distance);
            add(found, level, shaft);
            for (Direction side : Direction.values()) {
                if (side.getAxis() != direction.getAxis()) {
                    for (int i = 1; i <= reach; i++) {
                        if (!add(found, level, shaft.relative(side, i))) {
                            break;
                        }
                    }
                }
            }
        }
        return found;
    }

    private static boolean add(List<MovingBlockRenderState> found, ClientLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof InnerBlock.Rotor<?>)) {
            return false;
        }
        MovingBlockRenderState block = new MovingBlockRenderState();
        block.randomSeedPos = pos;
        block.blockPos = pos;
        block.blockState = state.setValue(InnerBlock.Rotor.SPINNING, false);
        block.biome = level.getBiome(pos);
        block.level = level;
        found.add(block);
        return true;
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.rotor.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.mulPose((switch (state.axis.getAxis()) {
                case X -> Axis.XP;
                case Y -> Axis.YP;
                case Z -> Axis.ZP;
            }).rotationDegrees(state.angle));
            pose.translate(-0.5f, -0.5f, -0.5f);
            for (MovingBlockRenderState block : state.rotor) {
                pose.pushPose();
                BlockPos offset = block.blockPos.subtract(state.blockPos);
                pose.translate(offset.getX(), offset.getY(), offset.getZ());
                collector.submitMovingBlock(pose, block);
                pose.popPose();
            }
            pose.popPose();
        }
        if (!state.item.isEmpty()) {
            pose.pushPose();
            pose.translate(0.5f, 2.5f, 0.5f);
            pose.mulPose(Axis.YP.rotationDegrees(state.angle));
            pose.scale(state.size, state.size, state.size);
            collector.submitItem(state.item, pose, 0xf000f0, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(PartEntity entity) {
        int length = Nbt.getIntOr(entity.shown(), "length", 0), reach = Nbt.getIntOr(entity.shown(), "reach", 0);
        AABB box = new AABB(entity.getBlockPos());
        if (entity.type() == PartType.BEARING) {
            return box.minmax(box.move(new Vec3(entity.facing().getOpposite().getUnitVec3i()).scale(length))).inflate(reach);
        }
        return box.expandTowards(0, 3, 0);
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
