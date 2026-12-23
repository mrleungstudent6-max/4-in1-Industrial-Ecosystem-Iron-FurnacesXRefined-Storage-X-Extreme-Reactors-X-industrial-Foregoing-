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
public interface IPlayerExt {
    default OptionalInt nexusOpenMenu(MenuProvider provider, BlockPos pos) { return nexusOpenMenu(provider, buffer -> buffer.writeBlockPos(pos)); }

    default OptionalInt nexusOpenMenu(MenuProvider provider, Consumer<RegistryFriendlyByteBuf> data) {
        return !(this instanceof ServerPlayer player) ? OptionalInt.empty() : player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() { return provider.getDisplayName(); }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player user) { return provider.createMenu(id, inventory, user); }

            @Override
            public void writeClientSideData(AbstractContainerMenu menu, RegistryFriendlyByteBuf buffer) { data.accept(buffer); }
        });
    }
}
