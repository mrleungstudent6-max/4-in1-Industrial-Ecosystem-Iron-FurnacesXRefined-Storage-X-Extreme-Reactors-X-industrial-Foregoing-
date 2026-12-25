package industrialnexus.neo.fabric;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** The server files of the configuration, for players who join. */
public record ConfigPayload(Map<String, String> files) implements CustomPacketPayload {
    public static final Type<ConfigPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("industrialnexus", "config"));
    public static final StreamCodec<FriendlyByteBuf, ConfigPayload> CODEC = ByteBufCodecs.<FriendlyByteBuf, String, String, Map<String, String>>map(LinkedHashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.stringUtf8(1 << 18)).map(ConfigPayload::new, ConfigPayload::files);

    @Override
    public Type<ConfigPayload> type() { return TYPE; }
}
