package industrialnexus.back;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Lifecycle;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.Nullable;

/** The registry of the components and what stacks of items and of fluids do with them. */
public final class Components {
    public static final ResourceKey<Registry<DataComponentType<?>>> KEY = ResourceKey.createRegistryKey(new ResourceLocation("industrialnexus", "data_component_type"));
    public static final Registry<DataComponentType<?>> REGISTRY = create();
    private static final Codec<DataComponentType<?>> TYPES = ResourceLocation.CODEC.flatXmap(id -> {
        DataComponentType<?> type = REGISTRY.get(id);
        return type == null ? DataResult.error(() -> "Unknown component " + id) : DataResult.success(type);
    }, type -> DataResult.success(REGISTRY.getKey(type)));
    /** The way in which newer versions of the game write components into files. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final Codec<Map<DataComponentType<?>, Object>> VALUES = new com.mojang.serialization.codecs.UnboundedMapCodec<DataComponentType<?>, Object>(TYPES, (Codec) ExtraCodecs.JSON).flatXmap(
            map -> {
                Map<DataComponentType<?>, Object> result = new LinkedHashMap<>();
                for (var e : map.entrySet()) {
                    DataResult<Object> value = ((DataComponentType) e.getKey()).codecOrThrow().parse(com.mojang.serialization.JsonOps.INSTANCE, e.getValue());
                    if (value.result().isEmpty()) return DataResult.error(() -> REGISTRY.getKey(e.getKey()) + ": " + value.error().get().message());
                    result.put(e.getKey(), value.result().get());
                }
                return DataResult.success(result);
            }, map -> {
                Map<DataComponentType<?>, Object> result = new LinkedHashMap<>();
                map.forEach((type, value) -> result.put(type, Back.orThrow(((DataComponentType) type).codecOrThrow().encodeStart(com.mojang.serialization.JsonOps.INSTANCE, value))));
                return DataResult.success(result);
            });

    private Components() {}

    /** Forge only looks after its own registries. Both sides of a connection fill this one in the same order. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Registry<DataComponentType<?>> create() {
        MappedRegistry<DataComponentType<?>> made = new MappedRegistry<>(KEY, Lifecycle.stable(), false);
        MappedRegistry root = (MappedRegistry) BuiltInRegistries.REGISTRY;
        synchronized (root) {
            root.unfreeze();
            root.register((ResourceKey) KEY, made, Lifecycle.stable());
            // 1.19.2 locks this registry itself, after all mods are done.
        }
        return made;
    }

    public static void init() {
        DataComponents.init();
        PatchouliDataComponents.init();
    }

    /** All that a tag says, by the types that are registered. */
    static Map<DataComponentType<?>, Object> all(@Nullable CompoundTag root) {
        Map<DataComponentType<?>, Object> result = new LinkedHashMap<>();
        if (root != null) for (DataComponentType<?> type : REGISTRY) {
            Object value = type.read(root);
            if (value != null) result.put(type, value);
        }
        return result;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static CompoundTag write(Map<DataComponentType<?>, Object> values, CompoundTag into) {
        values.forEach((type, value) -> ((DataComponentType) type).write(into, value, false));
        return into;
    }
}
