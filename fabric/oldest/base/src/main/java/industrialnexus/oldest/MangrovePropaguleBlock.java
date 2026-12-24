package industrialnexus.oldest;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public abstract class MangrovePropaguleBlock extends Block {
    public static final BooleanProperty HANGING = BlockStateProperties.HANGING;

    private MangrovePropaguleBlock() { super(Properties.of(net.minecraft.world.level.material.Material.PLANT)); }
}
