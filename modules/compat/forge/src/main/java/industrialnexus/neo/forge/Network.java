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
import net.minecraft.network.PacketListener;
import net.minecraft.network.PacketProcessor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.PacketType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import org.jspecify.annotations.Nullable;

/**
 * Carries the messages of the bundled mods. They may be bigger than one message of the game, so all of them
 * are cut into parts of one kind of message and put together again on the other side.
 */
public final class Network {
    private static final int PART_TO_CLIENT = 1_000_000, PART_TO_SERVER = 32_000;
    private static final int MOST_TO_CLIENT = 128 << 20, MOST_TO_SERVER = 8 << 20;
    private static final Map<Identifier, Entry<?>> ENTRIES = new HashMap<>();
    private static final Map<Connection, ByteArrayOutputStream> UNFINISHED = new WeakHashMap<>();
    private static @Nullable Channel<CustomPacketPayload> channel;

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

    private record Part(boolean last, byte[] bytes) implements CustomPacketPayload {
        private static final Type<Part> TYPE = new Type<>(Identifier.fromNamespaceAndPath("industrialnexus", "part"));
        private static final StreamCodec<RegistryFriendlyByteBuf, Part> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Part::last, ByteBufCodecs.BYTE_ARRAY, Part::bytes, Part::new);

        @Override
        public Type<Part> type() { return TYPE; }
    }

    static <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, @Nullable IPayloadHandler<T> onServer, @Nullable IPayloadHandler<T> onClient) {
        if (ENTRIES.put(type.id(), new Entry<>(type, codec, onServer, onClient)) != null) throw new IllegalStateException(type.id() + " is there twice");
    }

    /** Older versions of the protocol of this layer cannot connect. */
    static void open() {
        channel = ChannelBuilder.named(Identifier.fromNamespaceAndPath("industrialnexus", "main")).networkProtocolVersion(1).payloadChannel()
                .play().bidirectional().add(Part.TYPE, Part.CODEC, (part, context) -> {
                    enqueue(context, () -> receive(part, context));
                    context.setPacketHandled(true);
                }).build();
    }

    /** Forge's own way puts work into another queue than the messages of the game, but what a menu needs has to be there before the game opens it. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void enqueue(CustomPayloadEvent.Context context, Runnable work) {
        PacketProcessor queue = context.isServerSide() ? context.getSender().level().getServer().packetProcessor() : industrialnexus.neo.forge.client.ForgeClient.messages();
        if (queue.isSameThread()) work.run();
        else queue.scheduleIfPossible((PacketListener & PacketProcessor.Handler) context.getConnection().getPacketListener(), (Packet) new Work(work));
    }

    /** Never sent; it only waits in the queue. */
    private record Work(Runnable work) implements Packet<PacketListener> {
        @Override
        public PacketType<? extends Packet<PacketListener>> type() { throw new UnsupportedOperationException(); }

        @Override
        public void handle(PacketListener listener) { work.run(); }
    }

    public static void toClient(ServerPlayer player, CustomPacketPayload payload) { split(payload, player.registryAccess(), PART_TO_CLIENT, part -> player.connection.send(packet(NetworkDirection.PLAY_TO_CLIENT, part))); }

    public static void toServer(CustomPacketPayload payload, RegistryAccess registries, Consumer<Packet<?>> connection) { split(payload, registries, PART_TO_SERVER, part -> connection.accept(packet(NetworkDirection.PLAY_TO_SERVER, part))); }

    private static Packet<?> packet(NetworkDirection<?> direction, Part part) { return direction.buildPacket(channel, part); }

    @SuppressWarnings("unchecked")
    private static <T extends CustomPacketPayload> void split(T payload, RegistryAccess registries, int size, Consumer<Part> output) {
        Entry<T> entry = (Entry<T>) ENTRIES.get(payload.type().id());
        if (entry == null) throw new IllegalArgumentException(payload.type().id() + " is not registered");
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registries);
        try {
            buffer.writeIdentifier(payload.type().id());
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

    private static void receive(Part part, CustomPayloadEvent.Context context) {
        Connection connection = context.getConnection();
        try {
            byte[] bytes = part.bytes;
            if (!part.last || UNFINISHED.containsKey(connection)) {
                var all = UNFINISHED.computeIfAbsent(connection, c -> new ByteArrayOutputStream());
                all.writeBytes(bytes);
                if (all.size() > (context.isServerSide() ? MOST_TO_SERVER : MOST_TO_CLIENT)) throw new IllegalArgumentException("Message too long");
                if (!part.last) return;
                UNFINISHED.remove(connection);
                bytes = all.toByteArray();
            }
            Player player = context.isServerSide() ? context.getSender() : industrialnexus.neo.forge.client.ForgeClient.player();
            if (player == null) return;
            Consumer<CustomPacketPayload> reply = player instanceof ServerPlayer server ? payload -> toClient(server, payload) : industrialnexus.neo.neoforge.client.network.ClientPacketDistributor::sendToServer;
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), player.registryAccess());
            Identifier id = buffer.readIdentifier();
            Entry<?> entry = ENTRIES.get(id);
            if (entry == null) throw new IllegalArgumentException("Unknown message " + id);
            entry.handle(buffer, new Context(player, context.isServerSide() ? PacketFlow.SERVERBOUND : PacketFlow.CLIENTBOUND, reply));
        } catch (RuntimeException e) {
            UNFINISHED.remove(connection);
            LogUtils.getLogger().error("[Industrial Nexus] Could not handle a message", e);
            connection.disconnect(Component.literal("Industrial Nexus could not handle a message: " + e));
        }
    }
}
