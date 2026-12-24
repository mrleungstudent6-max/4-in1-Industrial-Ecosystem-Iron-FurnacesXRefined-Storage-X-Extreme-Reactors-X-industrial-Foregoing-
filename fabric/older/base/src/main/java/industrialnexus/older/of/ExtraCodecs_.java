package industrialnexus.older.of;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import java.util.function.Function;
import net.minecraft.network.chat.Component;

public final class ExtraCodecs_ {
    public static final Codec JSON = Codec.PASSTHROUGH.xmap(value -> value.convert(JsonOps.INSTANCE).getValue(), json -> new Dynamic<>(JsonOps.INSTANCE, json));
    public static final Codec COMPONENT = ((Codec<JsonElement>) JSON).flatXmap(json -> {
        try { return DataResult.success((Component) Component.Serializer.fromJson(json)); } catch (JsonParseException e) { return DataResult.error(e.getMessage()); }
    }, text -> DataResult.success(Component.Serializer.toJsonTree(text)));

    private ExtraCodecs_() {}

    @SuppressWarnings("unchecked")
    public static Codec validate(Codec codec, Function check) { return codec.flatXmap(check, check); }
}
