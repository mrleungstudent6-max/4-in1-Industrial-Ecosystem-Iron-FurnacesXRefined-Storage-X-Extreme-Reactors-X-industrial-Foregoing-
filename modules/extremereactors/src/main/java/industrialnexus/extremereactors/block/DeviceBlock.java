package industrialnexus.extremereactors.block;

import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.Part;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.entity.RedstonePortEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/** A part in the hull that does something. It has a block entity and, in a complete machine, looks outward. */
public class DeviceBlock extends PartBlock implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
    public static final BooleanProperty ASSEMBLED = BooleanProperty.create("assembled");
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");
    /** Set when the port gives something out, clear when it takes something in. */
    public static final BooleanProperty OUTPUT = BooleanProperty.create("output");
    /** Set while there is something on the outside to exchange with. */
    public static final BooleanProperty LINKED = BooleanProperty.create("linked");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public DeviceBlock(Part part, Properties properties) {
        super(part, properties);
        BlockState state = defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ASSEMBLED, false);
        for (BooleanProperty extra : new BooleanProperty[]{ACTIVE, OUTPUT, LINKED, LIT}) {
            if (state.hasProperty(extra)) {
                state = state.setValue(extra, false);
            }
        }
        registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ASSEMBLED);
    }

    public static class Controller extends DeviceBlock {
        public Controller(Part part, Properties properties) {
            super(part, properties);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ASSEMBLED, ACTIVE);
        }
    }

    public static class Port extends DeviceBlock {
        public Port(Part part, Properties properties) {
            super(part, properties);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ASSEMBLED, OUTPUT, LINKED);
        }
    }

    public static class Injector extends DeviceBlock {
        public Injector(Part part, Properties properties) {
            super(part, properties);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ASSEMBLED, LINKED);
        }
    }

    public static class Redstone extends DeviceBlock {
        public Redstone(Part part, Properties properties) {
            super(part, properties);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACING, ASSEMBLED, LIT);
        }

        @Override
        protected boolean isSignalSource(BlockState state) {
            return true;
        }

        @Override
        protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction towards) {
            return state.getValue(LIT) && state.getValue(ASSEMBLED) && state.getValue(FACING) == towards.getOpposite()
                    && level.getBlockEntity(pos) instanceof RedstonePortEntity port && port.givesSignal() ? 15 : 0;
        }

        // Only NeoForge asks for it.
        public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
            return true;
        }
    }

    @Override
    public BlockState assembled(BlockState state, EnumSet<Direction> outward) {
        return state.setValue(ASSEMBLED, true).setValue(FACING, outward.iterator().next());
    }

    @Override
    public BlockState loose(BlockState state) {
        state = state.setValue(ASSEMBLED, false).setValue(FACING, Direction.NORTH);
        for (BooleanProperty extra : new BooleanProperty[]{ACTIVE, LINKED, LIT}) {
            if (state.hasProperty(extra)) {
                state = state.setValue(extra, false);
            }
        }
        return state;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return Content.entityFor(part, pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean moved) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PartEntity entity) {
            entity.neighborChanged();
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (!state.is(next.getBlock()) && part.type() == PartType.REDSTONE_PORT) {
            level.updateNeighborsAt(pos, this);
        }
    }

    /** Removes a part with a wrench and drops it. */
    static void takeOut(BlockState state, ServerLevel level, BlockPos pos, Player player, ItemStack wrench) {
        if (player.mayBuild()) {
            Block.dropResources(state, level, pos, level.getBlockEntity(pos), player, wrench);
            level.removeBlock(pos, false);
        }
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                          InteractionHand hand, BlockHitResult hit) {
        if (stack.is(Content.WRENCHES)) {
            if (player.isSecondaryUseActive()) {
                if (level instanceof ServerLevel server) {
                    takeOut(state, server, pos, player, stack);
                }
                return InteractionResult.SUCCESS;
            }
            if (state.hasProperty(OUTPUT)) {
                if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PartEntity entity) {
                    entity.setOutput(!state.getValue(OUTPUT));
                }
                return InteractionResult.SUCCESS;
            }
        }
        // Buckets and tanks work directly on the ports.
        if (state.getValue(ASSEMBLED) && !level.isClientSide()
                && ItemAccess.forPlayerInteraction(player, hand).getCapability(Capabilities.Fluid.ITEM) != null) {
            var tank = level.getCapability(Capabilities.Fluid.BLOCK, pos, state.getValue(FACING));
            if (tank != null) {
                FluidUtil.interactWithFluidHandler(player, hand, pos, tank);
                return InteractionResult.SUCCESS_SERVER;
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSecondaryUseActive()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof PartEntity entity) {
            if (entity.machine() == null) {
                tellProblem(server, pos, player);
            } else if (entity.hasMenu() && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(entity, pos);
            } else {
                return InteractionResult.PASS;
            }
        }
        return InteractionResult.SUCCESS;
    }
}
