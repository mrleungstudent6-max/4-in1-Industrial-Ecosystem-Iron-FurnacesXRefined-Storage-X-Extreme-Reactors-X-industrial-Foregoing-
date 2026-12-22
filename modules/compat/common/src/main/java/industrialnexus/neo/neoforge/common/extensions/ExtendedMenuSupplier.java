package industrialnexus.neo.neoforge.common.extensions;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface ExtendedMenuSupplier<T extends AbstractContainerMenu> {
    T create(int windowId, Inventory inv, RegistryFriendlyByteBuf data);
}
