package industrialnexus.older.of;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

public final class CraftingContainer_ {
    private CraftingContainer_() {}

    public static List getItems(CraftingContainer grid) {
        List<ItemStack> items = new ArrayList<>(grid.getContainerSize());
        for (int i = 0; i < grid.getContainerSize(); i++) items.add(grid.getItem(i));
        return items;
    }
}
