package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import industrialnexus.neo.neoforge.client.model.data.ModelData;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Methods that NeoForge adds to block entities. */
public interface IBlockEntityExt {
    private BlockEntity self() { return (BlockEntity) this; }

    default void invalidateCapabilities() { if (self().getLevel() != null) CapabilityHooks.invalidate(self().getLevel(), self().getBlockPos()); }

    default ModelData nexusModelData() { return ModelData.EMPTY; }
}
