package com.refinedmods.refinedstorage.common.support;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;

public class RefinedStorageSlotWidget extends SlotWidget {
    private final AbstractBaseScreen<?> screen;

    RefinedStorageSlotWidget(final AbstractBaseScreen<?> screen,
                             final Slot slot,
                             final Minecraft minecraft,
                             final int containerWidth,
                             final int leftPos,
                             final int topPos) {
        super(slot, minecraft, containerWidth, leftPos, topPos, defaultTooltip(minecraft));
        this.screen = screen;
    }

    @Override
    protected void extractWidgetRenderState(final GuiGraphicsExtractor graphics) {
        screen.extractSlot(graphics, this);
    }

    public void extractSlotContents(final GuiGraphicsExtractor graphics) {
        super.extractWidgetRenderState(graphics);
    }

    void extractHighlightOnly(final GuiGraphicsExtractor graphics) {
        if (slot().isActive()) {
            extractSlotHighlight(graphics, SLOT_HIGHLIGHT_BACK_SPRITE);
            extractSlotHighlight(graphics, SLOT_HIGHLIGHT_FRONT_SPRITE);
        }
    }

    void updatePosition(final int leftPos, final int topPos) {
        // The slots move when scrolling or resizing.
        setX(slot().x + leftPos - 1);
        setY(slot().y + topPos - 1);
    }

    @Override
    protected void extractTooltipForNextRenderPass(final GuiGraphicsExtractor graphics) {
        // The screen decides which tooltip is shown, see AbstractBaseScreen#extractTooltip.
    }

    void extractSlotTooltip(final GuiGraphicsExtractor graphics) {
        super.extractTooltipForNextRenderPass(graphics);
    }
}
