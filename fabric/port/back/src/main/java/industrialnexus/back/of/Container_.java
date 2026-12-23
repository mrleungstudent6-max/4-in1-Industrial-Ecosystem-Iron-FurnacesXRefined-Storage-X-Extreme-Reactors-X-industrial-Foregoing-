package industrialnexus.back.of;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public final class Container_ {
    private Container_() {}

    public static int getMaxStackSize(Container container, ItemStack stack) { return Math.min(container.getMaxStackSize(), stack.getMaxStackSize()); }
}
