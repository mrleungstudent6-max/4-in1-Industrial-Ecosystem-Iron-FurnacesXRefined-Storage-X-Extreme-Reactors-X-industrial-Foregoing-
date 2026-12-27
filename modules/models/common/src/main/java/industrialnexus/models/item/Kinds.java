package industrialnexus.models.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/** Named kinds of something, to which mods can add. */
public final class Kinds<T> {
    private final Map<ResourceLocation, MapCodec<? extends T>> byName = new ConcurrentHashMap<>();
    private final Map<MapCodec<? extends T>, ResourceLocation> names = new ConcurrentHashMap<>();
    private final Codec<MapCodec<? extends T>> kind = ResourceLocation.CODEC.flatXmap(id -> found(byName.get(id), id), codec -> found(names.get(codec), codec));

    private static <V> DataResult<V> found(V value, Object key) {
        return value == null ? DataResult.error(() -> "Unknown kind: " + key) : DataResult.success(value);
    }

    public void register(ResourceLocation id, MapCodec<? extends T> codec) {
        byName.put(id, codec);
        names.put(codec, id);
    }

    void vanilla(String name, MapCodec<? extends T> codec) {
        register(ResourceLocation.withDefaultNamespace(name), codec);
    }

    Codec<T> codec(Function<T, MapCodec<? extends T>> type) {
        return kind.dispatch("type", type, codec -> codec);
    }

    MapCodec<T> property(Function<T, MapCodec<? extends T>> type) {
        return kind.dispatchMap("property", type, codec -> codec);
    }
}
