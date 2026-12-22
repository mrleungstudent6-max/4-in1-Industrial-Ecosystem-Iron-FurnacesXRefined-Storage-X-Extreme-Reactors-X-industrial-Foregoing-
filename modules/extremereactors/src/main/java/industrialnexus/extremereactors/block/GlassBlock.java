package industrialnexus.extremereactors.block;

import industrialnexus.extremereactors.Part;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Glass that joins the same glass next to it. */
public class GlassBlock extends PartBlock {
    /** One bit for each joined side: down, up, north, south, west, east. */
    public static final IntegerProperty SIDES = IntegerProperty.create("sides", 0, 63);

    public GlassBlock(Part part, Properties properties) {
        super(part, properties);
        registerDefaultState(defaultBlockState().setValue(SIDES, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SIDES);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        int sides = 0;
        for (Direction side : Direction.values()) {
            if (context.getLevel().getBlockState(context.getClickedPos().relative(side)).is(this)) {
                sides |= 1 << side.get3DDataValue();
            }
        }
        return defaultBlockState().setValue(SIDES, sides);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction side,
                                     BlockPos neighbourPos, BlockState neighbour, RandomSource random) {
        int bit = 1 << side.get3DDataValue();
        int sides = state.getValue(SIDES);
        return state.setValue(SIDES, neighbour.is(this) ? sides | bit : sides & ~bit);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbour, Direction side) {
        return neighbour.is(this) || super.skipRendering(state, neighbour, side);
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return true;
    }
}
