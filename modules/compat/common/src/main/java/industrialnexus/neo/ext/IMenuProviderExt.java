package industrialnexus.neo.ext;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Methods that NeoForge adds to menu providers. */
public interface IMenuProviderExt {
    /** Data that the client needs to make its menu. */
    default void writeClientSideData(ServerPlayer player, AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) { writeClientSideData(menu, buffer); }

    default void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) {}
}
