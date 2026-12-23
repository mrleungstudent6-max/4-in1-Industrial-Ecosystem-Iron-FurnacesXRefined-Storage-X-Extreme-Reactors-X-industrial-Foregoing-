package industrialnexus.back.of;

import industrialnexus.back.RecipeOutput;
import net.minecraft.advancements.Criterion;
import net.minecraft.data.recipes.ShapedRecipeBuilder;

public final class ShapedRecipeBuilder_ {
    private ShapedRecipeBuilder_() {}

    public static ShapedRecipeBuilder unlockedBy(ShapedRecipeBuilder builder, String name, Criterion criterion) { return builder.unlockedBy(name, criterion.getTrigger()); }

    public static ShapedRecipeBuilder super_unlockedBy(ShapedRecipeBuilder builder, String name, Criterion criterion) { return unlockedBy(builder, name, criterion); }

    public static void save(ShapedRecipeBuilder builder, RecipeOutput output) { throw new UnsupportedOperationException("Recipes are not written here"); }

    public static void super_save(ShapedRecipeBuilder builder, RecipeOutput output) { save(builder, output); }
}
