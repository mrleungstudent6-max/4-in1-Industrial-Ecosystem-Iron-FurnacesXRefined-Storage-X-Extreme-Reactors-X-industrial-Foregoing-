package industrialnexus.back;

@FunctionalInterface
public interface ClientPlayNetworking$PlayPayloadHandler { void receive(CustomPacketPayload payload, ClientPlayNetworking$Context context); }
