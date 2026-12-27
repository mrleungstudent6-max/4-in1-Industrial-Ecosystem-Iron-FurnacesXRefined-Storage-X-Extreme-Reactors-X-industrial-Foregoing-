package industrialnexus.extremereactors.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;

import java.util.List;

/** A recipe that a machine looks up itself, so nothing of the crafting table side of recipes is used. */
public interface MachineRecipe extends Recipe<CraftingInput> {
    static <T extends MachineRecipe> List<T> all(ServerLevel level, RecipeType<T> type) {
        return industrialnexus.models.Recipes.of(level.recipeAccess()).byType(type).stream().map(RecipeHolder::value).toList();
    }

    @Override
    default boolean matches(CraftingInput input, Level level) {
        return false;
    }

    @Override
    default ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    default boolean isSpecial() {
        return true;
    }

    @Override
    default boolean showNotification() {
        return false;
    }

    @Override
    default String group() {
        return "";
    }

    @Override
    default PlacementInfo placementInfo() {
        return PlacementInfo.NOT_PLACEABLE;
    }

    @Override
    default RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC;
    }
}
