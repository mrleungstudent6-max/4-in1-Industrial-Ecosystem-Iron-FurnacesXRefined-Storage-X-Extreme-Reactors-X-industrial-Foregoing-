package industrialnexus.older.of;

import net.minecraft.world.item.ItemStack;

public final class ItemStack_ {
    private ItemStack_() {}

    public static ItemStack copyWithCount(ItemStack stack, int count) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    public static boolean isSameItem(ItemStack a, ItemStack b) { return a.is(b.getItem()); }
}
