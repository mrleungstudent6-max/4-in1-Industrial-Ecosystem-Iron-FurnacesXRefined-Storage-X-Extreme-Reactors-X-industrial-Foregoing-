package industrialnexus.back.of;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import industrialnexus.back.Back;
import net.minecraft.world.level.storage.loot.Serializer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class LootItemFunctionType_ {
    private LootItemFunctionType_() {}

    public static LootItemFunctionType make(MapCodec map) {
        Codec<LootItemFunction> codec = map.codec();
        return new LootItemFunctionType(new Serializer<LootItemFunction>() {
            @Override
            public void serialize(JsonObject json, LootItemFunction value, JsonSerializationContext context) { Back.orThrow(codec.encodeStart(JsonOps.INSTANCE, value)).getAsJsonObject().entrySet().forEach(e -> json.add(e.getKey(), e.getValue())); }

            @Override
            public LootItemFunction deserialize(JsonObject json, JsonDeserializationContext context) { return Back.orThrow(codec.parse(JsonOps.INSTANCE, json)); }
        });
    }
}
