package com.refinedmods.refinedstorage.neoforge.support.containermenu;






import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import com.refinedmods.refinedstorage.common.support.containermenu.ExtendedMenuProvider;
import com.refinedmods.refinedstorage.common.support.containermenu.MenuOpener;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;

public class MenuOpenerImpl implements MenuOpener {
    @Override
    public void openMenu(final ServerPlayer player, final MenuProvider menuProvider) {
        if (menuProvider instanceof ExtendedMenuProvider<?> extendedMenuProvider) {
            openExtendedMenu(player, extendedMenuProvider);
        } else {
            player.openMenu(menuProvider);
        }
    }

    private static <T> void openExtendedMenu(final ServerPlayer player,
                                             final ExtendedMenuProvider<T> extendedMenuProvider) {
        player.openMenu(new MenuProvider() {
            @Override
            public Component getDisplayName() {
                return extendedMenuProvider.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(final int id, final Inventory inventory, final Player p) {
                return extendedMenuProvider.createMenu(id, inventory, p);
            }

            @Override
            public void writeClientSideData(final ServerPlayer p, final AbstractContainerMenu menu,
                                            final RegistryFriendlyByteBuf buf) {
                extendedMenuProvider.getMenuCodec().encode(buf, extendedMenuProvider.getMenuData());
            }
        });
    }
}
