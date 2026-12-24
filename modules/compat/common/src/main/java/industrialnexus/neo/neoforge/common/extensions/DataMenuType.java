package industrialnexus.neo.neoforge.common.extensions;

import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** A menu that needs data from the server. The data comes in its own packet, right before the one with which vanilla opens the menu. */
public final class DataMenuType<T extends AbstractContainerMenu> extends MenuType<T> {
    private static int containerId = -1;
    private static byte[] data = new byte[0];
    private final ExtendedMenuSupplier<T> factory;

    public DataMenuType(ExtendedMenuSupplier<T> factory) {
        super(null, FeatureFlags.VANILLA_SET);
        this.factory = factory;
    }

    /** The data for the menu that opens next; only on the main thread of the client. */
    public static void receive(MenuDataPayload payload) {
        containerId = payload.containerId();
        data = payload.data();
    }

    @Override
    public T create(int id, Inventory inventory) {
        byte[] bytes = id == containerId ? data : new byte[0];
        return factory.create(id, inventory, new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), inventory.player.registryAccess()));
    }
}
