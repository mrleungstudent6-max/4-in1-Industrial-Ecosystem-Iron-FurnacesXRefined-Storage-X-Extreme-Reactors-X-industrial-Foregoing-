package industrialnexus.back;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface RecipeCraftingHolder {
    default void setRecipeUsed(@Nullable RecipeHolder<?> recipe) { if (this instanceof net.minecraft.world.inventory.RecipeHolder h) h.setRecipeUsed(recipe == null ? null : recipe.value()); }

    default @Nullable RecipeHolder<?> getRecipeUsed() { return this instanceof net.minecraft.world.inventory.RecipeHolder h ? RecipeHolder.ofNullable(h.getRecipeUsed()) : null; }

    default void awardUsedRecipes(Player player, List<ItemStack> items) { if (this instanceof net.minecraft.world.inventory.RecipeHolder h) h.awardUsedRecipes(player, items); }
}
