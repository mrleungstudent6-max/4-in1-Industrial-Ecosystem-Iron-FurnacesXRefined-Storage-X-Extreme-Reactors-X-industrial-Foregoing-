package industrialnexus.older.of;

import industrialnexus.older.SlotLook;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class Slot_ {
    private Slot_() {}

    public static boolean isHighlightable(Slot slot) { return !(slot instanceof SlotLook look) || look.isHighlightable(); }

    public static void setByPlayer(Slot slot, ItemStack stack) { slot.set(stack); }
}
