package industrialnexus.back.of;

import industrialnexus.back.RecipeHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeType;

/** The recipe types of JEI. */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class RecipeType_ {
    private RecipeType_() {}

    public static mezz.jei.api.recipe.RecipeType createFromVanilla(RecipeType type) { return new mezz.jei.api.recipe.RecipeType(BuiltInRegistries.RECIPE_TYPE.getKey(type), RecipeHolder.class); }
}
