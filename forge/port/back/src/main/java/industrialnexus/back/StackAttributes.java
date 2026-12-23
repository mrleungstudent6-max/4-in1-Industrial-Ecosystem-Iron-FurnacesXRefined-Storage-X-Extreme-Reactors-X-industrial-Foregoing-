package industrialnexus.back;

import net.minecraft.world.item.ItemStack;

/** An item that may make its attributes for each stack. */
public interface StackAttributes {
    default ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) { return ItemAttributeModifiers.EMPTY; }
}
