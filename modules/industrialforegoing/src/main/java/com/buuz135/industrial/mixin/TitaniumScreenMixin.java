// Written for Industrial Nexus (2026-12): not part of the original Industrial Foregoing.
package com.buuz135.industrial.mixin;

import com.hrznstudio.titanium.client.screen.container.BasicAddonScreen;
import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.hrznstudio.titanium.network.locator.instance.EmptyLocatorInstance;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;

/** Closes the empty screen of a block this client does not have, see {@link TitaniumMenuMixin}. */
@Mixin(value = BasicAddonScreen.class, remap = false)
public abstract class TitaniumScreenMixin extends AbstractContainerScreen<BasicAddonContainer> {
    private TitaniumScreenMixin(BasicAddonContainer menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (menu.getLocatorInstance() instanceof EmptyLocatorInstance) {
            onClose();
        }
    }
}
