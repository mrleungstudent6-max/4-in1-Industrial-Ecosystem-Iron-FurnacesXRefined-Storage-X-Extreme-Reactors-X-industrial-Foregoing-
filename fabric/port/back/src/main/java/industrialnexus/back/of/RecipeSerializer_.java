package industrialnexus.back.of;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import industrialnexus.back.RecipeCodecs;
import industrialnexus.back.RecipeIds;
import industrialnexus.back.RegistryFriendlyByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class RecipeSerializer_ {
    private RecipeSerializer_() {}

    public static Recipe impl_fromJson(RecipeSerializer serializer, ResourceLocation id, JsonObject json) {
        return RecipeIds.read(id, () -> {
            DataResult<Recipe<?>> result = ((RecipeCodecs) serializer).codec().codec().parse(JsonOps.INSTANCE, json);
            return result.result().orElseThrow(() -> new JsonParseException(result.error().get().message()));
        });
    }

    public static Recipe impl_fromNetwork(RecipeSerializer serializer, ResourceLocation id, FriendlyByteBuf buf) { return RecipeIds.read(id, () -> (Recipe<?>) ((RecipeCodecs) serializer).streamCodec().decode(RegistryFriendlyByteBuf.of(buf))); }

    public static void impl_toNetwork(RecipeSerializer serializer, FriendlyByteBuf buf, Recipe recipe) { ((RecipeCodecs) serializer).streamCodec().encode(RegistryFriendlyByteBuf.of(buf), recipe); }
}
