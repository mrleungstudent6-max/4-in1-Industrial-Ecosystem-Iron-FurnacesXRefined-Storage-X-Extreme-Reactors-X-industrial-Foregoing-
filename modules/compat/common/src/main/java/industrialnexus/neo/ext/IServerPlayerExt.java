package industrialnexus.neo.ext;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import java.util.OptionalInt;
import java.util.function.Consumer;

/** Methods that NeoForge adds to players. */
public interface IServerPlayerExt {
    default OptionalInt openMenu(MenuProvider provider, BlockPos pos) { return openMenu(provider, buffer -> buffer.writeBlockPos(pos)); }

    default OptionalInt openMenu(MenuProvider provider, Consumer<RegistryFriendlyByteBuf> data) {
        return ((ServerPlayer) this).openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() { return provider.getDisplayName(); }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) { return provider.createMenu(id, inventory, player); }

            @Override
            public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) { data.accept(buffer); }
        });
    }
}
