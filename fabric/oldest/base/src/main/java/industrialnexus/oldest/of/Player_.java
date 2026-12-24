package industrialnexus.oldest.of;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public final class Player_ {
    private Player_() {}

    public static void sendSystemMessage(Player player, Component text) { player.sendMessage(text, Util.NIL_UUID); }
}
