package industrialnexus.neo.ext;

import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;

public interface IRecipeManagerExt {
    default RecipeMap recipeMap() { return ((RecipeManager) this).recipes; }
}
