package industrialnexus.back;

import industrialnexus.back.CustomPacketPayload.Type;
import industrialnexus.back.CustomPacketPayload.TypeAndCodec;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** The packets of the modules. Here Fabric only knows them by their names. */
@SuppressWarnings({"unchecked", "rawtypes"})
public final class PayloadTypeRegistry {
    private static final PayloadTypeRegistry TO_SERVER = new PayloadTypeRegistry(), TO_CLIENT = new PayloadTypeRegistry();
    private final Map<ResourceLocation, StreamCodec> codecs = new ConcurrentHashMap<>();

    private PayloadTypeRegistry() {}

    public static PayloadTypeRegistry playC2S() { return TO_SERVER; }

    public static PayloadTypeRegistry playS2C() { return TO_CLIENT; }

    /** There is no time for settings before the game here, so these go out when a player joins. */
    public static PayloadTypeRegistry configurationS2C() { return TO_CLIENT; }

    public TypeAndCodec register(Type type, StreamCodec codec) {
        if (codecs.putIfAbsent(type.id(), codec) != null) throw new IllegalArgumentException("Packet " + type.id() + " is already registered");
        return new TypeAndCodec(type, codec);
    }

    private StreamCodec codec(ResourceLocation id) {
        StreamCodec codec = codecs.get(id);
        if (codec == null) throw new IllegalArgumentException("Packet " + id + " is not registered");
        return codec;
    }

    public FriendlyByteBuf write(CustomPacketPayload payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        codec(payload.type().id()).encode(RegistryFriendlyByteBuf.of(buf), payload);
        return buf;
    }

    public CustomPacketPayload read(ResourceLocation id, FriendlyByteBuf buf) { return (CustomPacketPayload) codec(id).decode(RegistryFriendlyByteBuf.of(buf)); }

    boolean knows(ResourceLocation id) { return codecs.containsKey(id); }

    static PayloadTypeRegistry of(CustomPacketPayload payload) { return TO_CLIENT.codecs.containsKey(payload.type().id()) ? TO_CLIENT : TO_SERVER; }

    public static FriendlyByteBuf writeAny(CustomPacketPayload payload) { return of(payload).write(payload); }
}
