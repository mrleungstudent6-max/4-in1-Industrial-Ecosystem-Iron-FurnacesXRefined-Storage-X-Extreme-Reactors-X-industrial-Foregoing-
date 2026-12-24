package industrialnexus.older;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;

/** An empty slot that shows by turns what fits into it. */
public final class CyclingSlotBackground {
    private final int slot;
    private List<ResourceLocation> icons = List.of();
    private int time;

    public CyclingSlotBackground(int slot) { this.slot = slot; }

    public void tick(List<ResourceLocation> icons) {
        if (!this.icons.equals(icons)) {
            this.icons = icons;
            time = 0;
        } else time++;
    }

    public void render(AbstractContainerMenu menu, GuiGraphics graphics, float tick, int left, int top) {
        Slot at = menu.getSlot(slot);
        if (icons.isEmpty() || at.hasItem()) return;
        ResourceLocation icon = icons.get(time / 30 % icons.size());
        graphics.blit(left + at.x, top + at.y, 0, 16, 16, Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(icon));
    }
}
