// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer.recipes;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

/** Recipes that clients show, in parts, because a packet may not be larger than 1 MiB. */
public record RecipesPayload(List<RecipeHolder<?>> recipes, boolean last) implements CustomPacketPayload {
    public static final Type<RecipesPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("industrialnexus_transfer", "recipes"));
    // As in the files of the recipes: this version of NeoForge cannot send its fluid ingredients the short way.
    private static final StreamCodec<RegistryFriendlyByteBuf, RecipeHolder<?>> RECIPE = StreamCodec.composite(
            ResourceKey.streamCodec(Registries.RECIPE), RecipeHolder::id, ByteBufCodecs.fromCodecWithRegistriesTrusted(Recipe.CODEC), RecipeHolder::value, RecipeHolder::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, RecipesPayload> CODEC = StreamCodec.composite(
            RECIPE.apply(ByteBufCodecs.list()), RecipesPayload::recipes, ByteBufCodecs.BOOL, RecipesPayload::last, RecipesPayload::new);

    @Override
    public Type<RecipesPayload> type() { return TYPE; }
}
