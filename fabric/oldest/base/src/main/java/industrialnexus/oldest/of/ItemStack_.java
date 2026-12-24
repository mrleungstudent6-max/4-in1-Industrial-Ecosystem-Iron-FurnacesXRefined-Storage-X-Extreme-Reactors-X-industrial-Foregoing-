package industrialnexus.oldest.of;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;

public final class ItemStack_ {
    private ItemStack_() {}

    public static Holder getItemHolder(ItemStack stack) { return stack.getItem().builtInRegistryHolder(); }

    public static boolean is(ItemStack stack, Holder item) { return stack.getItem() == item.value(); }
}
