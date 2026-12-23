package industrialnexus.back.of;

import industrialnexus.back.ClientPlayNetworking$Context;
import industrialnexus.back.ClientPlayNetworking$PlayPayloadHandler;
import industrialnexus.back.CustomPacketPayload;
import industrialnexus.back.PayloadTypeRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

public final class ClientPlayNetworking_ {
    private ClientPlayNetworking_() {}

    public static boolean registerGlobalReceiver(CustomPacketPayload.Type type, ClientPlayNetworking$PlayPayloadHandler handler) {
        return ClientPlayNetworking.registerGlobalReceiver(type.id(), (client, listener, buf, sender) -> {
            CustomPacketPayload payload = PayloadTypeRegistry.playS2C().read(type.id(), buf);
            client.execute(() -> { if (client.player != null) handler.receive(payload, new ClientPlayNetworking$Context(client, sender)); });
        });
    }

    public static void send(CustomPacketPayload payload) { ClientPlayNetworking.send(payload.type().id(), PayloadTypeRegistry.playC2S().write(payload)); }
}
