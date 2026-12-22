package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import industrialnexus.neo.neoforge.model.data.ModelData;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Methods that NeoForge adds to block entities. */
public interface IBlockEntityExt {
    private BlockEntity self() { return (BlockEntity) this; }

    /** The block entity is in the level and may look around. Called before its first tick. */
    default void onLoad() { requestModelDataUpdate(); }

    default void onChunkUnloaded() {}

    default void invalidateCapabilities() { if (self().getLevel() != null) CapabilityHooks.invalidate(self().getLevel(), self().getBlockPos()); }

    default ModelData getModelData() { return ModelData.EMPTY; }

    /** The data is read whenever the block is drawn, so nothing has to be kept. */
    default void requestModelDataUpdate() {}
}
