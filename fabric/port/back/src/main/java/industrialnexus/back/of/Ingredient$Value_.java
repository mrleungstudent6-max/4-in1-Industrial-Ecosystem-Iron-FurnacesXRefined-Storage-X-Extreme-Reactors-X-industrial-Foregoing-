package industrialnexus.back.of;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.crafting.Ingredient;

public final class Ingredient$Value_ {
    public static final Codec<Ingredient.Value> CODEC = ExtraCodecs.JSON.comapFlatMap(json -> {
        try {
            return DataResult.success(Ingredient.valueFromJson(json.getAsJsonObject()));
        } catch (RuntimeException e) { return DataResult.error(() -> String.valueOf(e.getMessage())); }
    }, Ingredient.Value::serialize);

    private Ingredient$Value_() {}

    public static com.google.gson.JsonObject impl_serialize(Ingredient.Value value) {
        com.google.gson.JsonObject json = new com.google.gson.JsonObject();
        value.getItems().stream().findFirst().ifPresent(stack -> json.addProperty("item", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString()));
        return json;
    }
}
