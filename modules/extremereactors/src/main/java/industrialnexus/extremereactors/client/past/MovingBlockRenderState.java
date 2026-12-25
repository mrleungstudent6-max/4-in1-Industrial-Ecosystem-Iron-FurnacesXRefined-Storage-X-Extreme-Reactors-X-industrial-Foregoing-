// Written for Industrial Nexus (2026-12).
package industrialnexus.extremereactors.client.past;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** A block that is drawn away from its place. */
public final class MovingBlockRenderState {
    public BlockPos randomSeedPos = BlockPos.ZERO, blockPos = BlockPos.ZERO;
    public BlockState blockState = Blocks.AIR.defaultBlockState();
    public Holder<Biome> biome;
    public Level level;
}
