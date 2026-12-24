package industrialnexus.oldest.of;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class ServerPlayer_ {
    private ServerPlayer_() {}

    public static void sendSystemMessage(ServerPlayer player, Component text) { player.sendMessage(text, Util.NIL_UUID); }
}
