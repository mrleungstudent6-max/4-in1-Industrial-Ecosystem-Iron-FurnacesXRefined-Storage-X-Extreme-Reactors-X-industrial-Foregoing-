// Written for Industrial Nexus (2026-12).
package industrialnexus.neo.fabric;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Recipes that clients show, in parts, because a packet may not be larger than 1 MiB. The Fabric API for this Minecraft has nothing for them. */
public record RecipesPayload(List<RecipeHolder<?>> recipes, boolean last) implements CustomPacketPayload {
    private static final int PART = 200;
    public static final Type<RecipesPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("industrialnexus", "recipes"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipesPayload> CODEC = StreamCodec.composite(
            RecipeHolder.STREAM_CODEC.apply(ByteBufCodecs.list()), RecipesPayload::recipes, ByteBufCodecs.BOOL, RecipesPayload::last, RecipesPayload::new);

    public static List<RecipesPayload> split(List<RecipeHolder<?>> recipes) {
        List<RecipesPayload> parts = new ArrayList<>();
        int from = 0;
        do {
            int to = Math.min(from + PART, recipes.size());
            parts.add(new RecipesPayload(List.copyOf(recipes.subList(from, to)), to == recipes.size()));
            from = to;
        } while (from < recipes.size());
        return parts;
    }

    @Override
    public Type<RecipesPayload> type() { return TYPE; }
}
