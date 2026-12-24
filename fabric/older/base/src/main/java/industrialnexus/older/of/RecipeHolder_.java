package industrialnexus.older.of;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.RecipeHolder;

public final class RecipeHolder_ {
    private RecipeHolder_() {}

    public static void awardUsedRecipes(RecipeHolder holder, Player player, List items) { holder.awardUsedRecipes(player); }
}
