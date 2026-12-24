package industrialnexus.older.of;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.Recipe;

public final class ServerPlayer_ {
    private ServerPlayer_() {}

    public static ServerLevel serverLevel(ServerPlayer player) { return player.getLevel(); }

    /** There is no such trigger yet. */
    public static void triggerRecipeCrafted(ServerPlayer player, Recipe recipe, List items) {}
}
