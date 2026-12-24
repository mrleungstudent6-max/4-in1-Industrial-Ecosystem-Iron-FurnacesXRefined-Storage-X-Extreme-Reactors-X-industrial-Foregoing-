package industrialnexus.older.of;

import industrialnexus.older.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public final class AbstractContainerScreen_ {
    private AbstractContainerScreen_() {}

    public static void renderSlotHighlight(GuiGraphics graphics, int x, int y, int z) { AbstractContainerScreen.renderSlotHighlight(graphics.pose(), x, y, z); }
}
