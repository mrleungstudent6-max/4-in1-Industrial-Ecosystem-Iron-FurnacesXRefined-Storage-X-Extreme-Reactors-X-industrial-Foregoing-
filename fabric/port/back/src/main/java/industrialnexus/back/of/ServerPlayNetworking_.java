package industrialnexus.back.of;

import industrialnexus.back.CustomPacketPayload;
import industrialnexus.back.PayloadTypeRegistry;
import industrialnexus.back.ServerPlayNetworking$Context;
import industrialnexus.back.ServerPlayNetworking$PlayPayloadHandler;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class ServerPlayNetworking_ {
    private ServerPlayNetworking_() {}

    public static boolean registerGlobalReceiver(CustomPacketPayload.Type type, ServerPlayNetworking$PlayPayloadHandler handler) {
        return ServerPlayNetworking.registerGlobalReceiver(type.id(), (server, player, listener, buf, sender) -> {
            CustomPacketPayload payload = PayloadTypeRegistry.playC2S().read(type.id(), buf);
            server.execute(() -> { if (!player.hasDisconnected()) handler.receive(payload, new ServerPlayNetworking$Context(server, player, sender)); });
        });
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) { ServerPlayNetworking.send(player, payload.type().id(), PayloadTypeRegistry.playS2C().write(payload)); }
}
