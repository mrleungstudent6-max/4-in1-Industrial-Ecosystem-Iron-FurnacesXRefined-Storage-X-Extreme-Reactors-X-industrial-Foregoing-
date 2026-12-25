// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Sends packets from the client. The class of NeoForge for that does not exist in the version for Minecraft 1.21.6. */
public final class ToServer {
    private ToServer() { }

    public static void sendToServer(CustomPacketPayload first, CustomPacketPayload... more) {
        var connection = Objects.requireNonNull(Minecraft.getInstance().getConnection());
        connection.send(new ServerboundCustomPayloadPacket(first));
        for (CustomPacketPayload payload : more) connection.send(new ServerboundCustomPayloadPacket(payload));
    }
}
