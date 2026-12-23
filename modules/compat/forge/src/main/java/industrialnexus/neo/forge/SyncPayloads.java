package industrialnexus.neo.forge;

import industrialnexus.neo.neoforge.attachment.AttachmentType;
import industrialnexus.neo.neoforge.network.PacketDistributor;
import industrialnexus.neo.neoforge.registries.NeoForgeRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** What clients need to know from the server and Forge does not tell them. */
public final class SyncPayloads {
    private SyncPayloads() {}

    /** The settings of the server, by the name of their file. */
    public record Config(Map<String, String> files) implements CustomPacketPayload {
        public static final Type<Config> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("industrialnexus", "config"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Config> CODEC = ByteBufCodecs.<RegistryFriendlyByteBuf, String, String, Map<String, String>>map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.stringUtf8(1 << 20)).map(Config::new, Config::files);

        @Override
        public Type<Config> type() { return TYPE; }
    }

    /** Something that a bundled mod keeps on an entity, for the players who see it. */
    public record Attachment(int entity, AttachmentType<?> kind, Object value) implements CustomPacketPayload {
        public static final Type<Attachment> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("industrialnexus", "attachment"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Attachment> CODEC = StreamCodec.of((buffer, payload) -> {
            buffer.writeVarInt(payload.entity);
            buffer.writeResourceLocation(NeoForgeRegistries.ATTACHMENT_TYPES.getKey(payload.kind));
            codec(payload.kind).encode(buffer, payload.value);
        }, buffer -> {
            int entity = buffer.readVarInt();
            AttachmentType<?> type = NeoForgeRegistries.ATTACHMENT_TYPES.get(buffer.readResourceLocation());
            return new Attachment(entity, type, codec(type).decode(buffer));
        });

        @SuppressWarnings("unchecked")
        private static StreamCodec<RegistryFriendlyByteBuf, Object> codec(AttachmentType<?> type) { return (StreamCodec<RegistryFriendlyByteBuf, Object>) (StreamCodec<?, ?>) type.sync; }

        @Override
        public Type<Attachment> type() { return TYPE; }
    }

    public static void changed(Entity entity, AttachmentType<?> type, Object value) {
        if (type.sync != null && !entity.level().isClientSide()) PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, new Attachment(entity.getId(), type, value));
    }

    static void sendAll(Entity entity, ServerPlayer to) {
        entity.nexus$data().attachments().forEach((type, value) -> {
            if (type.sync != null) PacketDistributor.sendToPlayer(to, new Attachment(entity.getId(), type, value));
        });
    }
}
