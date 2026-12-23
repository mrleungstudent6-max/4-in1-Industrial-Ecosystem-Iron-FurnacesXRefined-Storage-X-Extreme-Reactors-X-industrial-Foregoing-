package industrialnexus.extremereactors.client;

import industrialnexus.extremereactors.Nbt;
import net.minecraft.util.RandomSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.block.InnerBlock;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Draws the turning rotor for a rotor bearing, and the item being made for a reprocessor's collector. */
final class InsideRenderer implements BlockEntityRenderer<PartEntity> {
    private record Block(BlockPos pos, BlockState state) {
    }

    /** What is remembered about a rotor between frames. */
    private static final class Spin {
        List<Block> rotor = List.of();
        long scanned = -1000;
        double lastTime;
        float angle;
    }

    /** Degrees per tick above which a rotor would seem to stand still or turn backwards. */
    private static final float FASTEST = 37;

    private final Map<PartEntity, Spin> spins = new WeakHashMap<>();
    private final ItemRenderer items;
    private final BlockRenderDispatcher blocks;

    InsideRenderer(BlockEntityRendererProvider.Context context) {
        items = context.getItemRenderer();
        blocks = context.getBlockRenderDispatcher();
    }

    private static List<Block> scan(PartEntity bearing, ClientLevel level) {
        Direction direction = bearing.facing().getOpposite();
        int length = bearing.shown().getInt("length"), reach = bearing.shown().getInt("reach");
        List<Block> found = new ArrayList<>();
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

    private static boolean add(List<Block> found, ClientLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof InnerBlock.Rotor<?>)) {
            return false;
        }
        found.add(new Block(pos, state.setValue(InnerBlock.Rotor.SPINNING, false)));
        return true;
    }

    @Override
    public void render(PartEntity entity, float partial, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(entity.getLevel() instanceof ClientLevel level)) {
            return;
        }
        double time = level.getGameTime() + partial;
        if (entity.type() == PartType.BEARING && entity.shown().getBoolean("visible")) {
            Spin spin = spins.computeIfAbsent(entity, e -> new Spin());
            if (level.getGameTime() - spin.scanned > 20 || level.getGameTime() < spin.scanned) {
                spin.scanned = level.getGameTime();
                spin.rotor = scan(entity, level);
            }
            float speed = Math.min(FASTEST, entity.shown().getInt("rpm") * 0.3f);
            spin.angle = (float) ((spin.angle + speed * Math.clamp(time - spin.lastTime, 0, 5)) % 360);
            spin.lastTime = time;
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);
            pose.mulPose((switch (entity.facing().getAxis()) {
                case X -> Axis.XP;
                case Y -> Axis.YP;
                case Z -> Axis.ZP;
            }).rotationDegrees(spin.angle));
            pose.translate(-0.5f, -0.5f, -0.5f);
            for (Block block : spin.rotor) {
                pose.pushPose();
                BlockPos offset = block.pos.subtract(entity.getBlockPos());
                pose.translate(offset.getX(), offset.getY(), offset.getZ());
                blocks.getModelRenderer().tesselateBlock(level, blocks.getBlockModel(block.state), block.state, block.pos, pose,
                        buffers.getBuffer(ItemBlockRenderTypes.getMovingBlockRenderType(block.state)), false, RandomSource.create(),
                        block.state.getSeed(block.pos), OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
            pose.popPose();
        } else if (entity.type() == PartType.COLLECTOR) {
            Nbt.string(entity.shown(), "item").ifPresent(id -> {
                ItemStack stack = new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
                float size = 0.4f + entity.shown().getInt("progress") * 0.06f;
                pose.pushPose();
                pose.translate(0.5f, 2.5f, 0.5f);
                pose.mulPose(Axis.YP.rotationDegrees((float) (time * 4 % 360)));
                pose.scale(size, size, size);
                items.renderStatic(stack, ItemDisplayContext.FIXED, 0xf000f0, OverlayTexture.NO_OVERLAY, pose, buffers, level, 0);
                pose.popPose();
            });
        }
    }

    @Override
    public AABB getRenderBoundingBox(PartEntity entity) {
        int length = entity.shown().getInt("length"), reach = entity.shown().getInt("reach");
        AABB box = new AABB(entity.getBlockPos());
        if (entity.type() == PartType.BEARING) {
            return box.minmax(box.move(Vec3.atLowerCornerOf(entity.facing().getOpposite().getNormal()).scale(length))).inflate(reach);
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
