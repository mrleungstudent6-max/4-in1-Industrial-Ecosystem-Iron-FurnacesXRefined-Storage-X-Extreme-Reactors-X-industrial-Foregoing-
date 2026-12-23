package industrialnexus.back.of;

import industrialnexus.back.RecipeHolder;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;

public final class ServerPlayer_ {
    private ServerPlayer_() {}

    public static void triggerRecipeCrafted(ServerPlayer player, RecipeHolder recipe, List items) { player.triggerRecipeCrafted(recipe.value(), items); }
}
