package industrialnexus.extremereactors.block;

import industrialnexus.extremereactors.Part;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

import java.util.EnumSet;
import java.util.List;

/** The hull. Its look depends on whether it is on a face, an edge or a corner of the machine. */
public class CasingBlock extends PartBlock {
    /** Matches the numbers of the casing models. */
    public static final IntegerProperty SHAPE = IntegerProperty.create("shape", 0, 21);

    private static final List<String> SHAPES = List.of("", "face", "ds", "de", "dn", "dw", "us", "ue", "un", "uw", "se", "ne",
            "nw", "sw", "dsw", "dse", "dne", "dnw", "usw", "use", "une", "unw");

    public CasingBlock(Part part, Properties properties) {
        super(part, properties);
        registerDefaultState(defaultBlockState().setValue(SHAPE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE);
    }

    @Override
    public BlockState assembled(BlockState state, EnumSet<Direction> outward) {
        if (outward.size() < 2) {
            return state.setValue(SHAPE, 1);
        }
        StringBuilder key = new StringBuilder();
        for (Direction side : new Direction[]{Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            if (outward.contains(side)) {
                key.append(side.getName().charAt(0));
            }
        }
        return state.setValue(SHAPE, Math.max(1, SHAPES.indexOf(key.toString())));
    }

    @Override
    public BlockState loose(BlockState state) {
        return state.setValue(SHAPE, 0);
    }
}
