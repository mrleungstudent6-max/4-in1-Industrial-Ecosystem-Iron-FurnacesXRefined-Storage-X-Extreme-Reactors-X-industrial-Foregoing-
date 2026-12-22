package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.ext.BlockHooks;
import industrialnexus.neo.ext.IBlockExt;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.common.extensions.IForgeBlock;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = Block.class, priority = 900)
public abstract class BlockMixin implements IForgeBlock {
    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        if (!BlockHooks.REMOVAL.in(this)) return IForgeBlock.super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
        BlockState changed = ((Block) (Object) this).playerWillDestroy(level, pos, state, player);
        return ((IBlockExt) this).onDestroyedByPlayer(changed, level, pos, player, player.getMainHandItem().copy(), willHarvest, fluid);
    }
}
