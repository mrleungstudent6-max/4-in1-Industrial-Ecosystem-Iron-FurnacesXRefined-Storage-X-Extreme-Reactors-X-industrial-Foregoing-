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

    /** The updates that vanilla makes when a block is set, for a block entity that changed how its block looks. */
    default void markAndNotifyBlock(BlockPos pos, @Nullable LevelChunk chunk, BlockState oldState, BlockState newState, int flags, int limit) {
        Level level = (Level) this;
        level.setBlocksDirty(pos, oldState, newState);
        if ((flags & 2) != 0) level.sendBlockUpdated(pos, oldState, newState, flags);
        if ((flags & 1) != 0) level.updateNeighborsAt(pos, oldState.getBlock());
    }

    /** Loaders without this manager take the data of a block entity when they draw its chunk section again. */
    default ModelDataRefresh getModelDataManager() { return ModelDataRefresh.INSTANCE; }

    final class ModelDataRefresh {
        private static final ModelDataRefresh INSTANCE = new ModelDataRefresh();

        public void requestRefresh(BlockEntity entity) {}
    }
}
