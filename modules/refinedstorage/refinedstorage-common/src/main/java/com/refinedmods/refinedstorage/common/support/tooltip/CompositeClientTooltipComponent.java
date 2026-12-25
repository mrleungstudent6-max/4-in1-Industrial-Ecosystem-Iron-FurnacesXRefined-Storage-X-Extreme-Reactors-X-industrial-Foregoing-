// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.support.tooltip;

import java.util.List;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

public class CompositeClientTooltipComponent implements ClientTooltipComponent {
    private final List<ClientTooltipComponent> children;

    public CompositeClientTooltipComponent(final List<ClientTooltipComponent> children) {
        this.children = children;
    }

    @Override
    public int getHeight(final Font font) {
        return children.stream().mapToInt(c -> c.getHeight(font)).sum();
    }

    @Override
    public int getWidth(final Font font) {
        return children.stream().mapToInt(c -> c.getWidth(font)).max().orElse(0);
    }

    @Override
    public void renderImage(final Font font, final int x, final int y, final int w, final int h,
                             final GuiGraphics graphics) {
        int yy = y;
        for (final ClientTooltipComponent child : children) {
            child.renderImage(font, x, yy, w, h, graphics);
            yy += child.getHeight(font);
        }
    }

    @Override
    public void renderText(final Font font, final int x, final int y, final org.joml.Matrix4f pose,
                           final net.minecraft.client.renderer.MultiBufferSource.BufferSource buffer) {
        int yy = y;
        for (final ClientTooltipComponent child : children) {
            child.renderText(font, x, yy, pose, buffer);
            yy += child.getHeight(font);
        }
    }
}
