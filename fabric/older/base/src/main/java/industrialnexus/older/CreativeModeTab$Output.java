package industrialnexus.older;

import java.util.Collection;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public interface CreativeModeTab$Output {
    void accept(ItemStack stack, CreativeModeTab$TabVisibility where);

    default void accept(ItemStack stack) { accept(stack, CreativeModeTab$TabVisibility.PARENT_AND_SEARCH_TABS); }

    default void accept(ItemLike item, CreativeModeTab$TabVisibility where) { accept(new ItemStack(item), where); }

    default void accept(ItemLike item) { accept(new ItemStack(item)); }

    default void acceptAll(Collection<ItemStack> stacks) { stacks.forEach(this::accept); }
}
