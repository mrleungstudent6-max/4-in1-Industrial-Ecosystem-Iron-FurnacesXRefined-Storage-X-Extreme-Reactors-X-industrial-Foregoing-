package industrialnexus.back.of;

import industrialnexus.back.ItemAttributeModifiers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Item_ {
    private Item_() {}

    public static int getDefaultMaxStackSize(Item item) { return item.getMaxStackSize(); }

    public static ItemAttributeModifiers getDefaultAttributeModifiers(Item item) { return ItemAttributeModifiers.EMPTY; }

    public static void super_verifyComponentsAfterLoad(Item item, ItemStack stack) {}
}
