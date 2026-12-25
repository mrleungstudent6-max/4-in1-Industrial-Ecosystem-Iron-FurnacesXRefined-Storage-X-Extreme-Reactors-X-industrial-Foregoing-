// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.support.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;

public class SmallTextClientTooltipComponent implements ClientTooltipComponent {
    private final Component text;

    public SmallTextClientTooltipComponent(final Component text) {
        this.text = text;
    }

    @Override
    public void renderText(final Font font, final int x, final int y, final org.joml.Matrix4f pose,
                           final net.minecraft.client.renderer.MultiBufferSource.BufferSource buffer) {
        SmallText.render(font, text.getVisualOrderText(), x, y, -1, pose, buffer, SmallText.TOOLTIP_SCALE);
    }

    @Override
    public int getHeight(final Font font) {
        return 9;
    }

    @Override
    public int getWidth(final Font font) {
        return (int) (font.width(text) * SmallText.correctScale(SmallText.TOOLTIP_SCALE));
    }
}
