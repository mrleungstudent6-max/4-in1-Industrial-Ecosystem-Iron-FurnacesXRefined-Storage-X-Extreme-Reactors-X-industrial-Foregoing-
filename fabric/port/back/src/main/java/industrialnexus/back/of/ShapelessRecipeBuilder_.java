package industrialnexus.back.of;

import industrialnexus.back.RecipeOutput;
import net.minecraft.advancements.Criterion;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;

public final class ShapelessRecipeBuilder_ {
    private ShapelessRecipeBuilder_() {}

    public static ShapelessRecipeBuilder unlockedBy(ShapelessRecipeBuilder builder, String name, Criterion criterion) { return builder.unlockedBy(name, criterion.getTrigger()); }

    public static ShapelessRecipeBuilder super_unlockedBy(ShapelessRecipeBuilder builder, String name, Criterion criterion) { return unlockedBy(builder, name, criterion); }

    public static void save(ShapelessRecipeBuilder builder, RecipeOutput output) { throw new UnsupportedOperationException("Recipes are not written here"); }

    public static void super_save(ShapelessRecipeBuilder builder, RecipeOutput output) { save(builder, output); }
}
