package industrialnexus.back;

import net.minecraft.world.item.ItemStack;

/** Recipes of the smithing table have no template yet: the first slot is the base. */
public record SmithingRecipeInput(ItemStack template, ItemStack base, ItemStack addition) implements RecipeInput {
    @Override
    public ItemStack getItem(int slot) { return slot == 0 ? base : slot == 1 ? addition : ItemStack.EMPTY; }

    @Override
    public int size() { return 2; }
}
