package industrialnexus.back.of;

import industrialnexus.back.CraftingInput;
import industrialnexus.back.CraftingInput$Positioned;
import net.minecraft.world.inventory.CraftingContainer;

public final class CraftingContainer_ {
    private CraftingContainer_() {}

    public static CraftingInput asCraftInput(CraftingContainer c) { return asPositionedCraftInput(c).input(); }

    public static CraftingInput$Positioned asPositionedCraftInput(CraftingContainer c) { return CraftingInput.ofPositioned(c.getWidth(), c.getHeight(), c.getItems()); }
}
