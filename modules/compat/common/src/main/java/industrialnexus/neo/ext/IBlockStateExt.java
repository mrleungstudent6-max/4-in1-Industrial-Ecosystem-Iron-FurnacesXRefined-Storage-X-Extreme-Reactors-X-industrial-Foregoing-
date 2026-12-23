package industrialnexus.neo.ext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Methods that NeoForge adds to block states. */
public interface IBlockStateExt {
    default boolean canHarvestBlock(BlockGetter level, BlockPos pos, Player player) { return player.hasCorrectToolForDrops((BlockState) this); }

    default SoundType getSoundType(LevelReader level, BlockPos pos, @Nullable Entity entity) { return ((BlockState) this).getSoundType(); }
}
