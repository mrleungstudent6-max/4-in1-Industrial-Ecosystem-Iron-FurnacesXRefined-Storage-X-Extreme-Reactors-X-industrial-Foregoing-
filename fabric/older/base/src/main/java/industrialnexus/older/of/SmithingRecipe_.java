package industrialnexus.older.of;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.UpgradeRecipe;

public final class SmithingRecipe_ {
    private SmithingRecipe_() {}

    public static boolean isTemplateIngredient(UpgradeRecipe recipe, ItemStack stack) { return false; }

    public static boolean isBaseIngredient(UpgradeRecipe recipe, ItemStack stack) { return recipe.base.test(stack); }
}
