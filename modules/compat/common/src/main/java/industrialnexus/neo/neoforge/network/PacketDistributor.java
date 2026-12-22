package industrialnexus.neo.neoforge.network;

import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jspecify.annotations.Nullable;

public final class PacketDistributor {
    private PacketDistributor() {}

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) { player.connection.send(new ClientboundCustomPayloadPacket(payload)); }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z, double radius, CustomPacketPayload payload) {
        level.getServer().getPlayerList().broadcast(excluded, x, y, z, radius, level.dimension(), new ClientboundCustomPayloadPacket(payload));
    }
}
