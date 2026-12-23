package industrialnexus.back;

import net.minecraft.world.item.ItemStack;

public record SingleRecipeInput(ItemStack item) implements RecipeInput {
    @Override
    public ItemStack getItem(int slot) { return item; }

    @Override
    public int size() { return 1; }
}
