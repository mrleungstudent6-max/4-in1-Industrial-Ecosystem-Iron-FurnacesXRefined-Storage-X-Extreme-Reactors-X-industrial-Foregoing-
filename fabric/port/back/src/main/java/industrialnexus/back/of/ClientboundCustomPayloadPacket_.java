package industrialnexus.back.of;

import industrialnexus.back.CustomPacketPayload;
import industrialnexus.back.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.Packet;

public final class ClientboundCustomPayloadPacket_ {
    private ClientboundCustomPayloadPacket_() {}

    public static Packet<?> make(CustomPacketPayload payload) { return ServerPlayNetworking.createS2CPacket(payload.type().id(), PayloadTypeRegistry.playS2C().write(payload)); }
}
