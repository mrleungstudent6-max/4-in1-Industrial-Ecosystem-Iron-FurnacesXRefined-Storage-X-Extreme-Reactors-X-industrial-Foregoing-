package industrialnexus.back.of;

import industrialnexus.back.CustomPacketPayload;
import industrialnexus.back.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketSender;

public final class PacketSender_ {
    private PacketSender_() {}

    public static void sendPacket(PacketSender sender, CustomPacketPayload payload) { sender.sendPacket(payload.type().id(), PayloadTypeRegistry.writeAny(payload)); }
}
