package industrialnexus.neo.fabric.client;

import industrialnexus.neo.neoforge.network.handling.IPayloadContext;
import industrialnexus.neo.neoforge.network.handling.IPayloadHandler;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

public final class ClientNetwork {
    private ClientNetwork() {}

    private record Context(Player player, PacketFlow flow, Consumer<CustomPacketPayload> sender) implements IPayloadContext {
        @Override
        public void reply(CustomPacketPayload payload) { sender.accept(payload); }
    }

    public static <T extends CustomPacketPayload> void receive(CustomPacketPayload.Type<T> type, IPayloadHandler<T> handler) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.handle(payload, new Context(context.player(), PacketFlow.CLIENTBOUND, context.responseSender()::sendPacket)));
    }
}
