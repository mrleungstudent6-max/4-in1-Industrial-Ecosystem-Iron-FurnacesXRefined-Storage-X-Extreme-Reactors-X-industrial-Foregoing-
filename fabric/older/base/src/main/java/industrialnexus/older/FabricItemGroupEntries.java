package industrialnexus.older;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** What is in a tab, and what the search shows of it. */
public final class FabricItemGroupEntries implements CreativeModeTab$Output {
    final List<ItemStack> display = new ArrayList<>(), search = new ArrayList<>();
    private final CreativeModeTab$ItemDisplayParameters parameters;

    FabricItemGroupEntries(CreativeModeTab$ItemDisplayParameters parameters) { this.parameters = parameters; }

    public CreativeModeTab$ItemDisplayParameters getContext() { return parameters; }

    @Override
    public void accept(ItemStack stack, CreativeModeTab$TabVisibility where) {
        if (where != CreativeModeTab$TabVisibility.SEARCH_TAB_ONLY) display.add(stack);
        if (where != CreativeModeTab$TabVisibility.PARENT_TAB_ONLY) search.add(stack);
    }
}
