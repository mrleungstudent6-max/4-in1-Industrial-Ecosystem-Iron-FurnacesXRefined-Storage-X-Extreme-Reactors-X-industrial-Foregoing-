package industrialnexus.back;

import industrialnexus.back.of.ServerPlayNetworking_;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ServerConfigurationNetworking {
    private ServerConfigurationNetworking() {}

    public static boolean canSend(ServerConfigurationPacketListenerImpl listener, CustomPacketPayload.Type type) { return ServerPlayNetworking.canSend(listener.player(), type.id()); }

    public static void send(ServerConfigurationPacketListenerImpl listener, CustomPacketPayload payload) { ServerPlayNetworking_.send(listener.player(), payload); }
}
