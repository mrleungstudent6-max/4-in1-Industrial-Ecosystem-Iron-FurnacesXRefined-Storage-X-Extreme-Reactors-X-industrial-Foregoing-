package industrialnexus.neo.ext;
import industrialnexus.neo.neoforge.client.model.data.ModelData;

import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Methods that NeoForge adds to block entities. */
public interface IBlockEntityExt {
    private BlockEntity self() { return (BlockEntity) this; }

    /** The block entity is in the level and may look around. Called before its first tick. */
    default void onLoad() { requestModelDataUpdate(); }

    /** An update packet from the server. */
    default void onDataPacket(net.minecraft.network.Connection connection, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket packet, net.minecraft.core.HolderLookup.Provider registries) {
        var tag = packet.getTag();
        if (!tag.isEmpty()) self().loadWithComponents(tag, registries);
    }

    /** The data that comes with a chunk. */
    default void handleUpdateTag(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) { self().loadWithComponents(tag, registries); }

    default void onChunkUnloaded() {}

    default void invalidateCapabilities() { if (self().getLevel() != null) CapabilityHooks.invalidate(self().getLevel(), self().getBlockPos()); }

    default ModelData getModelData() { return ModelData.EMPTY; }

    /** The data is read whenever the block is drawn, so nothing has to be kept. */
    default void requestModelDataUpdate() {}
}
