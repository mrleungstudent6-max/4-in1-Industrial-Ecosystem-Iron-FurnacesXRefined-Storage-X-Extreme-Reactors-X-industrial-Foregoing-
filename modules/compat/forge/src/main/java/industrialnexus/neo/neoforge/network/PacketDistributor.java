package industrialnexus.neo.neoforge.network;

import industrialnexus.neo.forge.Network;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public final class PacketDistributor {
    private PacketDistributor() {}

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) { Network.toClient(player, payload); }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z, double radius, CustomPacketPayload payload) {
        for (ServerPlayer player : level.players()) if (player != excluded && player.distanceToSqr(x, y, z) < radius * radius) sendToPlayer(player, payload);
    }
}
