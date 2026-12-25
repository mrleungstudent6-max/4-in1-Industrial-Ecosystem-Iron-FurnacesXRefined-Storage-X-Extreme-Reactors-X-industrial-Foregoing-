// Written for Industrial Nexus (2026-12).
package industrialnexus.extremereactors.client.past;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** What a renderer took from its block entity. */
public class BlockEntityRenderState {
    public static final int FULL_BRIGHT = 0xf000f0;

    public BlockPos blockPos = BlockPos.ZERO;
    public BlockState blockState = Blocks.AIR.defaultBlockState();
    public int lightCoords = FULL_BRIGHT;

    void take(BlockEntity entity) {
        blockPos = entity.getBlockPos();
        blockState = entity.getBlockState();
        lightCoords = entity.getLevel() == null ? FULL_BRIGHT : LevelRenderer.getLightColor(entity.getLevel(), blockPos);
    }
}
