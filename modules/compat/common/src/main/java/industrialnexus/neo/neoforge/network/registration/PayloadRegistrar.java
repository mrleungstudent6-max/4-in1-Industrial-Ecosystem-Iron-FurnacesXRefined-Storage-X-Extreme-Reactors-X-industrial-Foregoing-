package industrialnexus.neo.neoforge.network.registration;

import industrialnexus.neo.neoforge.network.handling.IPayloadHandler;
import industrialnexus.neo.platform.Services;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class PayloadRegistrar {
    public PayloadRegistrar versioned(String version) { return this; }

    public PayloadRegistrar optional() { return this; }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        Services.PLATFORM.registerPayload(type, codec, null, handler);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        Services.PLATFORM.registerPayload(type, codec, handler, null);
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> both) { return playBidirectional(type, codec, both, both); }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> server, IPayloadHandler<T> client) {
        Services.PLATFORM.registerPayload(type, codec, server, client);
        return this;
    }
}
