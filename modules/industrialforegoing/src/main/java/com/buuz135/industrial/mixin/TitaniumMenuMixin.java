// Written for Industrial Nexus (2026-12): not part of the original Industrial Foregoing.
package com.buuz135.industrial.mixin;

import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.hrznstudio.titanium.network.locator.LocatorInstance;
import com.hrznstudio.titanium.network.locator.instance.EmptyLocatorInstance;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import java.util.List;

/**
 * A client can be told to open a menu of a block it does not have (yet, or any more). Titanium then makes a menu without the
 * slots of the block, and the contents the server sends do not fit: the player was thrown out of the server.
 */
@Mixin(value = BasicAddonContainer.class, remap = false)
public abstract class TitaniumMenuMixin extends AbstractContainerMenu {
    @Shadow
    @Final
    private LocatorInstance locatorInstance;

    private TitaniumMenuMixin(MenuType<?> type, int id) {
        super(type, id);
    }

    @Override
    public void setItem(int slot, int stateId, ItemStack stack) {
        if (!(locatorInstance instanceof EmptyLocatorInstance)) {
            super.setItem(slot, stateId, stack);
        }
    }

    @Override
    public void initializeContents(int stateId, List<ItemStack> items, ItemStack carried) {
        if (!(locatorInstance instanceof EmptyLocatorInstance)) {
            super.initializeContents(stateId, items, carried);
        }
    }

    @Override
    public void setData(int id, int value) {
        if (!(locatorInstance instanceof EmptyLocatorInstance)) {
            super.setData(id, value);
        }
    }
}
