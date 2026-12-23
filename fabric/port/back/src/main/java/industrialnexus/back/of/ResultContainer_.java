package industrialnexus.back.of;

import industrialnexus.back.RecipeHolder;
import net.minecraft.world.inventory.ResultContainer;
import org.jetbrains.annotations.Nullable;

public final class ResultContainer_ {
    private ResultContainer_() {}

    public static void setRecipeUsed(ResultContainer container, @Nullable RecipeHolder recipe) { container.setRecipeUsed(recipe == null ? null : recipe.value()); }

    public static RecipeHolder getRecipeUsed(ResultContainer container) { return RecipeHolder.ofNullable(container.getRecipeUsed()); }
}
