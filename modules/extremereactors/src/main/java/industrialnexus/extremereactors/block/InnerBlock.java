package industrialnexus.extremereactors.block;

import industrialnexus.extremereactors.Part;
import industrialnexus.extremereactors.PartType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;

/** Parts for the inside of a machine. */
public class InnerBlock extends PartBlock {
    public InnerBlock(Part part, Properties properties) {
        super(part, properties);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return part.type() == PartType.CELL ? super.getShadeBrightness(state, level, pos) : 1;
    }

    public static class FuelRod extends InnerBlock {
        public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

        public FuelRod(Part part, Properties properties) {
            super(part, properties);
            registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.Y));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(AXIS);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(AXIS, context.getClickedFace().getAxis());
        }
    }

    /** Shaft: the axis and the directions with blades. */
    public enum ShaftShape implements StringRepresentable {
        X_NOBLADES, X_Y, X_Z, X_YZ, Y_NOBLADES, Y_X, Y_Z, Y_XZ, Z_NOBLADES, Z_X, Z_Y, Z_XY;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** @param blades axes that have a blade next to this shaft block */
        public static ShaftShape of(Direction.Axis axis, java.util.Set<Direction.Axis> blades) {
            StringBuilder name = new StringBuilder(axis.name()).append('_');
            int start = name.length();
            for (Direction.Axis other : Direction.Axis.values()) {
                if (other != axis && blades.contains(other)) {
                    name.append(other.name());
                }
            }
            return valueOf(name.length() == start ? name.append("NOBLADES").toString() : name.toString());
        }

        public Direction.Axis axis() {
            return Direction.Axis.valueOf(name().substring(0, 1));
        }
    }

    /** Blade: the axis of the shaft and the side of the shaft the blade is on. */
    public enum BladeShape implements StringRepresentable {
        X_Y_NEG, X_Y_POS, X_Z_NEG, X_Z_POS, Y_X_NEG, Y_X_POS, Y_Z_NEG, Y_Z_POS, Z_X_NEG, Z_X_POS, Z_Y_NEG, Z_Y_POS;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static BladeShape of(Direction.Axis shaft, Direction side) {
            return valueOf(shaft.name() + "_" + side.getAxis().name() + (side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? "_POS" : "_NEG"));
        }
    }

    /** A piece of the rotor. While the turbine is complete the block itself is invisible and the bearing draws the turning rotor. */
    public static class Rotor<S extends Enum<S> & StringRepresentable> extends InnerBlock {
        public static final BooleanProperty SPINNING = BooleanProperty.create("spinning");
        public static final EnumProperty<ShaftShape> SHAFT = EnumProperty.create("shape", ShaftShape.class);
        public static final EnumProperty<BladeShape> BLADE = EnumProperty.create("shape", BladeShape.class);

        protected Rotor(Part part, Properties properties) {
            super(part, properties);
            registerDefaultState(defaultBlockState().setValue(SPINNING, false));
        }

        @Override
        public BlockState loose(BlockState state) {
            return state.setValue(SPINNING, false);
        }

        @Override
        protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
            return Shapes.empty();
        }

        @Override
        protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            return Shapes.empty();
        }
    }

    public static class Shaft extends Rotor<ShaftShape> {
        public Shaft(Part part, Properties properties) {
            super(part, properties);
            registerDefaultState(defaultBlockState().setValue(SHAFT, ShaftShape.Y_NOBLADES));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(SPINNING, SHAFT);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(SHAFT, ShaftShape.of(context.getClickedFace().getAxis(), java.util.Set.of()));
        }
    }

    public static class Blade extends Rotor<BladeShape> {
        public Blade(Part part, Properties properties) {
            super(part, properties);
            registerDefaultState(defaultBlockState().setValue(BLADE, BladeShape.Y_X_POS));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(SPINNING, BLADE);
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext context) {
            Direction side = context.getClickedFace();
            BlockState on = context.getLevel().getBlockState(context.getClickedPos().relative(side.getOpposite()));
            Direction.Axis axis = side.getAxis() == Direction.Axis.Y ? Direction.Axis.Z : Direction.Axis.Y;
            if (on.getBlock() instanceof Shaft && on.getValue(SHAFT).axis() != side.getAxis()) {
                axis = on.getValue(SHAFT).axis();
            } else if (on.getBlock() instanceof Blade) {
                BlockState same = on.setValue(SPINNING, false);
                return on.is(this) ? same : defaultBlockState().setValue(BLADE, on.getValue(BLADE));
            }
            return defaultBlockState().setValue(BLADE, BladeShape.of(axis, side));
        }
    }
}
