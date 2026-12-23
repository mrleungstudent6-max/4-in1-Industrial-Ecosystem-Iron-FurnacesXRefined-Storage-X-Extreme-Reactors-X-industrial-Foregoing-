package industrialnexus.back.of;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class Block_ {
    private Block_() {}

    public static ItemStack getCloneItemStack(Block block, LevelReader level, BlockPos pos, BlockState state) { return block.getCloneItemStack(level, pos, state); }

    public static BlockState playerWillDestroy(Block block, Level level, BlockPos pos, BlockState state, Player player) {
        block.playerWillDestroy(level, pos, state, player);
        return state;
    }
}
