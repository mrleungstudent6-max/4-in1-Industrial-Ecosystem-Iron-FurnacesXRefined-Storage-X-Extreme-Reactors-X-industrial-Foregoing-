package industrialnexus.back.of;

import industrialnexus.back.RecipeIds;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

public final class Recipe_ {
    private Recipe_() {}

    public static ResourceLocation impl_getId(Recipe recipe) { return RecipeIds.of(recipe); }
}
