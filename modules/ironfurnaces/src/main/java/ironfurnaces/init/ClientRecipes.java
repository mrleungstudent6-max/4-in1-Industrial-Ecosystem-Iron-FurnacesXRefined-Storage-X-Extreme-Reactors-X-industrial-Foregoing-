// Industrial Nexus (2026-12): the generator recipes the server sent, for JEI. New file, not part of the original mod.
package ironfurnaces.init;

import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientRecipes {
    private static RecipeMap recipes = RecipeMap.EMPTY;

    private ClientRecipes() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RecipesReceivedEvent.class, (RecipesReceivedEvent event) -> recipes = event.getRecipeMap());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, (ClientPlayerNetworkEvent.LoggingOut event) -> recipes = RecipeMap.EMPTY);
    }

    public static RecipeMap recipes() {
        return recipes;
    }
}
