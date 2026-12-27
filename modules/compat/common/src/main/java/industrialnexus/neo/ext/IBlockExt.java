package industrialnexus.neo.ext;

import net.minecraft.util.TriState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;

/** Methods that NeoForge adds to blocks. */
public interface IBlockExt {
    default ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) { return ((net.minecraft.world.level.block.Block) this).getCloneItemStack(level, pos, state); }

    default BlockState getStateAtViewpoint(BlockState state, BlockGetter level, BlockPos pos, Vec3 viewpoint) { return state; }

    default TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) { return TriState.DEFAULT; }

    /** @return true if a tree must not turn this block into dirt */
    default boolean onTreeGrow(BlockState state, LevelReader level, BiConsumer<BlockPos, BlockState> placeFunction, RandomSource random, BlockPos pos, net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration tree) { return false; }

    default int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) { return state.getLightEmission(); }

    /** Takes the block away after a player broke it. */
    default boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, ItemStack tool, boolean willHarvest, FluidState fluid) {
        return level.isClientSide() ? level.setBlock(pos, fluid.createLegacyBlock(), 11) : level.removeBlock(pos, false);
    }

    default void onBlockStateChange(LevelReader level, BlockPos pos, BlockState oldState, BlockState newState) {}
}
