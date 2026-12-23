package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.conditions.ICondition;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.Nullable;

/** Only used while data is generated, which is done on NeoForge. */
public interface IRecipeOutputExt {
    default void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) { ((RecipeOutput) this).accept(id, recipe, advancement); }

    default RecipeOutput withConditions(ICondition... conditions) { return (RecipeOutput) this; }
}
