package industrialnexus.neo.forge;

import com.mojang.logging.LogUtils;
import industrialnexus.neo.neoforge.network.handling.IPayloadContext;
import industrialnexus.neo.neoforge.network.handling.IPayloadHandler;
import io.netty.buffer.Unpooled;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.Connection;
import industrialnexus.back.RegistryFriendlyByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import industrialnexus.back.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import industrialnexus.back.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.jetbrains.annotations.Nullable;

/**
 * Carries the messages of the bundled mods. They may be bigger than one message of the game, so all of them
 * are cut into parts of one kind of message and put together again on the other side.
 */
public final class Network {
    private static final String VERSION = "1";
    private static final int PART_TO_CLIENT = 1_000_000, PART_TO_SERVER = 32_000;
    private static final int MOST_TO_CLIENT = 128 << 20, MOST_TO_SERVER = 8 << 20;
    private static final Map<ResourceLocation, Entry<?>> ENTRIES = new HashMap<>();
    private static final Map<Connection, ByteArrayOutputStream> UNFINISHED = new WeakHashMap<>();
    private static @Nullable SimpleChannel channel;

    private Network() {}

    private record Entry<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, @Nullable IPayloadHandler<T> onServer, @Nullable IPayloadHandler<T> onClient) {
        private void handle(RegistryFriendlyByteBuf buffer, Context context) {
            IPayloadHandler<T> handler = context.flow == PacketFlow.SERVERBOUND ? onServer : onClient;
            if (handler == null) throw new IllegalArgumentException(type.id() + " does not go this way");
            handler.handle(codec.decode(buffer), context);
        }
    }

    private record Context(Player player, PacketFlow flow, Consumer<CustomPacketPayload> sender) implements IPayloadContext {
        @Override
        public void reply(CustomPacketPayload payload) { sender.accept(payload); }
    }

    private record Part(boolean last, byte[] bytes) {
        private void write(FriendlyByteBuf buffer) { buffer.writeBoolean(last).writeBytes(bytes); }

        private static Part read(FriendlyByteBuf buffer) {
            boolean last = buffer.readBoolean();
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return new Part(last, bytes);
        }
    }

    static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, @Nullable IPayloadHandler<T> onServer, @Nullable IPayloadHandler<T> onClient) {
        if (ENTRIES.put(type.id(), new Entry<>(type, codec, onServer, onClient)) != null) throw new IllegalStateException(type.id() + " is there twice");
    }

    /** Older versions of the protocol of this layer cannot connect. */
    static void open() {
        channel = NetworkRegistry.newSimpleChannel(new ResourceLocation("industrialnexus", "main"), () -> VERSION, VERSION::equals, VERSION::equals);
        channel.registerMessage(0, Part.class, Part::write, Part::read, (part, source) -> {
            NetworkEvent.Context context = source.get();
            context.enqueueWork(() -> receive(part, context));
            context.setPacketHandled(true);
        });
    }

    public static void toClient(ServerPlayer player, CustomPacketPayload payload) { split(payload, player.level().registryAccess(), PART_TO_CLIENT, part -> player.connection.send(packet(NetworkDirection.PLAY_TO_CLIENT, part))); }

    public static void toServer(CustomPacketPayload payload, RegistryAccess registries, Consumer<Packet<?>> connection) { split(payload, registries, PART_TO_SERVER, part -> connection.accept(packet(NetworkDirection.PLAY_TO_SERVER, part))); }

    private static Packet<?> packet(NetworkDirection direction, Part part) { return channel.toVanillaPacket(part, direction); }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void split(T payload, RegistryAccess registries, int size, Consumer<Part> output) {
        Entry<T> entry = (Entry<T>) ENTRIES.get(payload.type().id());
        if (entry == null) throw new IllegalArgumentException(payload.type().id() + " is not registered");
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
        try {
            buffer.writeResourceLocation(payload.type().id());
            entry.codec.encode(buffer, payload);
            do {
                byte[] bytes = new byte[Math.min(size, buffer.readableBytes())];
                buffer.readBytes(bytes);
                output.accept(new Part(!buffer.isReadable(), bytes));
            } while (buffer.isReadable());
        } finally {
            buffer.release();
        }
    }

    private static void receive(Part part, NetworkEvent.Context context) {
        boolean onServer = context.getDirection().getReceptionSide().isServer();
        Connection connection = context.getNetworkManager();
        try {
            byte[] bytes = part.bytes;
            if (!part.last || UNFINISHED.containsKey(connection)) {
                var all = UNFINISHED.computeIfAbsent(connection, c -> new ByteArrayOutputStream());
                all.writeBytes(bytes);
                if (all.size() > (onServer ? MOST_TO_SERVER : MOST_TO_CLIENT)) throw new IllegalArgumentException("Message too long");
                if (!part.last) return;
                UNFINISHED.remove(connection);
                bytes = all.toByteArray();
            }
            Player player = onServer ? context.getSender() : industrialnexus.neo.forge.client.ForgeClient.player();
            if (player == null) return;
            Consumer<CustomPacketPayload> reply = player instanceof ServerPlayer server ? payload -> toClient(server, payload) : industrialnexus.neo.neoforge.network.PacketDistributor::sendToServer;
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), player.level().registryAccess());
            ResourceLocation id = buffer.readResourceLocation();
            Entry<?> entry = ENTRIES.get(id);
            if (entry == null) throw new IllegalArgumentException("Unknown message " + id);
            entry.handle(buffer, new Context(player, onServer ? PacketFlow.SERVERBOUND : PacketFlow.CLIENTBOUND, reply));
        } catch (RuntimeException e) {
            UNFINISHED.remove(connection);
            LogUtils.getLogger().error("[Industrial Nexus] Could not handle a message", e);
            connection.disconnect(Component.literal("Industrial Nexus could not handle a message: " + e));
        }
    }
}
