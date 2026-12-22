package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.capabilities.BlockCapability;
import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

/** Methods that NeoForge adds to levels. */
public interface ILevelExt {
    default <T, C extends @Nullable Object> @Nullable T getCapability(BlockCapability<T, C> cap, BlockPos pos, C context) { return cap.getCapability((Level) this, pos, null, null, context); }

    default <T, C extends @Nullable Object> @Nullable T getCapability(BlockCapability<T, C> cap, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity entity, C context) {
        return cap.getCapability((Level) this, pos, state, entity, context);
    }

    default <T> @Nullable T getCapability(BlockCapability<T, @Nullable Void> cap, BlockPos pos) { return cap.getCapability((Level) this, pos, null, null, null); }

    default void invalidateCapabilities(BlockPos pos) { CapabilityHooks.invalidate((Level) this, pos); }

}
