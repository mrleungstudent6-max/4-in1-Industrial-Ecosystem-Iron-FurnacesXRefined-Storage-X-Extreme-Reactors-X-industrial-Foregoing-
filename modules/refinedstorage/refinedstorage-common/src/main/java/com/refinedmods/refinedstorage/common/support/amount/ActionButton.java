// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.support.amount;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

import static com.refinedmods.refinedstorage.common.support.Sprites.ICON_SIZE;
import static net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED;

public class ActionButton extends Button {
    @Nullable
    private ActionIcon icon;

    ActionButton(final int x,
                 final int y,
                 final int width,
                 final int height,
                 final Component message,
                 final OnPress onPress) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
    }

    @Override
    protected void renderWidget(final GuiGraphics graphics, final int mouseX, final int mouseY,
                                final float partialTicks) {
        super.renderWidget(graphics, mouseX, mouseY, partialTicks);
        if (icon != null) {
            graphics.blitSprite(GUI_TEXTURED, icon.getSprite(), getX() + 4, getY() + 4, ICON_SIZE, ICON_SIZE);
        }
    }

    @Override
    public void renderString(final GuiGraphics graphics, final Font font, final int color) {
        final int offset = icon != null ? (ICON_SIZE - 6) : 0;
        renderScrollingString(graphics, font, getMessage(), getX() + TEXT_MARGIN + offset, getY(),
            getX() + getWidth() + offset - TEXT_MARGIN, getY() + getHeight(), color);
    }

    public void setIcon(@Nullable final ActionIcon icon) {
        this.icon = icon;
    }
}
