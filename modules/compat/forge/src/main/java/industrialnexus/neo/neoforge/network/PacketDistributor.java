package industrialnexus.neo.neoforge.network;

import industrialnexus.neo.forge.Network;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

public final class PacketDistributor {
    private PacketDistributor() {}

    public static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload) { Network.toClient(player, payload); }

    public static void sendToPlayersNear(ServerLevel level, @Nullable ServerPlayer excluded, double x, double y, double z, double radius, CustomPacketPayload payload) {
        for (ServerPlayer player : level.players()) if (player != excluded && player.distanceToSqr(x, y, z) < radius * radius) sendToPlayer(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) { industrialnexus.neo.platform.ClientPlatform.get().send(payload); }

    public static void sendToPlayersTrackingEntityAndSelf(net.minecraft.world.entity.Entity entity, CustomPacketPayload payload) {
        if (entity instanceof ServerPlayer self && self.connection != null) sendToPlayer(self, payload);
        if (entity.level() instanceof ServerLevel level) for (var seen : level.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false)) if (seen != entity) sendToPlayer(seen, payload);
    }
}
