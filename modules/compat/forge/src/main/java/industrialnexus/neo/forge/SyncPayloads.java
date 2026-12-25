package industrialnexus.neo.forge;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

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

    public record Recipes(List<RecipeHolder<?>> recipes) implements CustomPacketPayload {
        public static final Type<Recipes> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("industrialnexus", "recipes"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Recipes> CODEC = RecipeHolder.STREAM_CODEC.apply(ByteBufCodecs.list()).map(Recipes::new, Recipes::recipes);

        @Override
        public Type<Recipes> type() { return TYPE; }
    }
}
