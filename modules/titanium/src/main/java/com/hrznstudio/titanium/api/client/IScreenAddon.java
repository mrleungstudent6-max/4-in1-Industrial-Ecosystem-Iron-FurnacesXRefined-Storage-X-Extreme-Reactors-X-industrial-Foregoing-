/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.api.client;

import com.hrznstudio.titanium.client.screen.asset.IAssetProvider;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Collections;
import java.util.List;

/**
 * Changed by Industrial Nexus: what handles input is a {@link com.hrznstudio.titanium.client.screen.addon.BasicScreenAddon}, because servers of other
 * loaders do not have GuiEventListener and machines that name this interface could not be loaded there.
 */
public interface IScreenAddon {
    /**
     * Draws the component in the background layer
     *
     * @param guiGraphics
     * @param screen       The current open screen
     * @param provider     The current asset provider used in the GUI
     * @param guiX         The gui X in the top left corner
     * @param guiY         The gui Y in the top left corner
     * @param mouseX       The current mouse X
     * @param mouseY       The current mouse Y
     * @param partialTicks Partial ticks
     */
    void drawBackgroundLayer(GuiGraphics guiGraphics, Screen screen, IAssetProvider provider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks);

    /**
     * Draws the component in the foreground layer
     *
     * @param guiGraphics
     * @param screen       The current open screen
     * @param provider     The current asset provider used in the GUI
     * @param guiX         The gui X in the top left corner
     * @param guiY         The gui Y in the top left corner
     * @param mouseX       The current mouse X
     * @param mouseY       The current mouse Y
     * @param partialTicks Partial Ticks
     */
    void drawForegroundLayer(GuiGraphics guiGraphics, Screen screen, IAssetProvider provider, int guiX, int guiY, int mouseX, int mouseY, float partialTicks);

    /**
     * A list of strings that will be drawn as a tooltip when `isInside` returns true
     *
     * @return Returns a list of tooltip lines represented as {@link Component}'s
     */
    default List<Component> getTooltipLines() {
        return Collections.emptyList();
    }

    /**
     * Called when init is called in the screen.
     *
     * @param screenX the left point of the Screen
     * @param screenY the top point of the Screen
     */
    default void init(int screenX, int screenY) {}

    /**
     * @return Returns true if the addon is part of the background, background rendering.
     */
    default boolean isBackground() {
        return false;
    }
}
