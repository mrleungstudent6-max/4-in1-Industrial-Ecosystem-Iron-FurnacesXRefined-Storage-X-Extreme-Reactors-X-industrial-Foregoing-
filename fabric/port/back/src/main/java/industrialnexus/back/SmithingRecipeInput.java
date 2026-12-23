package industrialnexus.back;

import net.minecraft.world.item.ItemStack;

public record SmithingRecipeInput(ItemStack template, ItemStack base, ItemStack addition) implements RecipeInput {
    @Override
    public ItemStack getItem(int slot) { return slot == 0 ? template : slot == 1 ? base : addition; }

    @Override
    public int size() { return 3; }
}
