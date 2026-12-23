package com.refinedmods.refinedstorage.fabric.support.containermenu;

import com.refinedmods.refinedstorage.common.support.containermenu.ExtendedMenuProvider;
import com.refinedmods.refinedstorage.common.support.containermenu.MenuOpener;
import industrialnexus.back.RegistryFriendlyByteBuf;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.Nullable;

/** Fabric for 1.20.1 wants the data of a menu already written. Changed for Industrial Nexus in 2026-12. */
public class MenuOpenerImpl implements MenuOpener {
    @Override
    public void openMenu(final ServerPlayer player, final MenuProvider menuProvider) {
        if (menuProvider instanceof ExtendedMenuProvider<?> extended) {
            openExtendedMenu(player, extended);
        } else {
            player.openMenu(menuProvider);
        }
    }

    private <T> void openExtendedMenu(final ServerPlayer player, final ExtendedMenuProvider<T> provider) {
        player.openMenu(new ExtendedScreenHandlerFactory() {
            @Nullable
            @Override
            public AbstractContainerMenu createMenu(final int syncId, final Inventory inventory, final Player user) {
                return provider.createMenu(syncId, inventory, user);
            }

            @Override
            public Component getDisplayName() {
                return provider.getDisplayName();
            }

            @Override
            public void writeScreenOpeningData(final ServerPlayer user, final FriendlyByteBuf buf) {
                provider.getMenuCodec().encode(RegistryFriendlyByteBuf.of(buf), provider.getMenuData());
            }
        });
    }
}
