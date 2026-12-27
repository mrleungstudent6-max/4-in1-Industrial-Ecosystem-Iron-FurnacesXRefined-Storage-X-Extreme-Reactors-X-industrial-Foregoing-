// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer.recipes;

import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.bus.api.Event;

/** The client has the recipes that a mod asked for with {@link RecipeSync}. */
public final class RecipesReceivedEvent extends Event {
    private final RecipeMap recipes;

    public RecipesReceivedEvent(RecipeMap recipes) { this.recipes = recipes; }

    public RecipeMap getRecipeMap() { return recipes; }
}
