package industrialnexus.neo.neoforge.client.network;

import industrialnexus.neo.forge.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ClientPacketDistributor {
    private ClientPacketDistributor() {}

    public static void sendToServer(CustomPacketPayload payload) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) Network.toServer(payload, connection.registryAccess(), connection::send);
    }
}
