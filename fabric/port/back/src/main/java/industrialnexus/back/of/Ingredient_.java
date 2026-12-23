package industrialnexus.back.of;

import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import industrialnexus.back.ByteBufCodecs;
import industrialnexus.back.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;

public final class Ingredient_ {
    public static final Codec<Ingredient> CODEC = codec(true);
    public static final Codec<Ingredient> CODEC_NONEMPTY = codec(false);
    public static final StreamCodec<Object, Ingredient> CONTENTS_STREAM_CODEC = ByteBufCodecs.simple((buf, value) -> value.toNetwork(buf), Ingredient::fromNetwork);

    private Ingredient_() {}

    private static Codec<Ingredient> codec(boolean empty) {
        return ExtraCodecs.JSON.comapFlatMap(json -> {
            try {
                if (json.isJsonArray() && json.getAsJsonArray().isEmpty()) return empty ? DataResult.success(Ingredient.EMPTY) : DataResult.error(() -> "An ingredient must not be empty");
                return DataResult.success(Ingredient.fromJson(json));
            } catch (RuntimeException e) { return DataResult.error(() -> String.valueOf(e.getMessage())); }
        }, value -> {
            JsonElement json = value.toJson();
            return json;
        });
    }
}
