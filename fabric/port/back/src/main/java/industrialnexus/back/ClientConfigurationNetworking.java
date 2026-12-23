package industrialnexus.back;

import industrialnexus.back.of.ClientPlayNetworking_;

public final class ClientConfigurationNetworking {
    private ClientConfigurationNetworking() {}

    public static boolean registerGlobalReceiver(CustomPacketPayload.Type type, ClientConfigurationNetworking$ConfigurationPayloadHandler handler) { return ClientPlayNetworking_.registerGlobalReceiver(type, (payload, context) -> handler.receive(payload, new ClientConfigurationNetworking$Context())); }
}
