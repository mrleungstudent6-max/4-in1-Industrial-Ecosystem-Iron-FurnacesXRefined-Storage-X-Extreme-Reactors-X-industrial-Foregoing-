package industrialnexus.extremereactors.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Lets a computer use the machine. What it offers is in the {@code computer} package, which needs ComputerCraft. */
public class ComputerPortEntity extends PartEntity {
    public ComputerPortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }
}
