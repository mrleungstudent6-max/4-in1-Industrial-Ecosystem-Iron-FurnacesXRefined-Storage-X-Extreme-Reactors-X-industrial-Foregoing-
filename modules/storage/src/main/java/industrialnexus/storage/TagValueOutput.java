package industrialnexus.storage;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.slf4j.Logger;

/** Writes to a compound. */
public final class TagValueOutput implements ValueOutput {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final HolderLookup.Provider registries;
    private final DynamicOps<Tag> ops;
    private final CompoundTag tag;

    private TagValueOutput(HolderLookup.Provider registries, DynamicOps<Tag> ops, CompoundTag tag) {
        this.registries = registries;
        this.ops = ops;
        this.tag = tag;
    }

    public static TagValueOutput create(HolderLookup.Provider registries) { return create(registries, new CompoundTag()); }

    /** Adds to what is in the compound. */
    public static TagValueOutput create(HolderLookup.Provider registries, CompoundTag tag) {
        return new TagValueOutput(registries, registries.createSerializationContext(NbtOps.INSTANCE), tag);
    }

    public CompoundTag buildResult() { return tag; }

    @Override public CompoundTag tag() { return tag; }
    @Override public HolderLookup.Provider lookup() { return registries; }

    private static Optional<Tag> result(String key, DataResult<Tag> result) {
        result.error().ifPresent(e -> LOGGER.warn("Could not save all of the value '{}': {}", key, e.message()));
        return result.resultOrPartial();
    }

    @Override public <T> void store(String key, Codec<T> codec, T value) { result(key, codec.encodeStart(ops, value)).ifPresent(t -> tag.put(key, t)); }

    @Override
    public <T> void store(MapCodec<T> codec, T value) {
        if (result("", codec.encoder().encodeStart(ops, value)).orElse(null) instanceof CompoundTag values) tag.merge(values);
    }

    @Override public void putBoolean(String key, boolean value) { tag.putBoolean(key, value); }
    @Override public void putByte(String key, byte value) { tag.putByte(key, value); }
    @Override public void putShort(String key, short value) { tag.putShort(key, value); }
    @Override public void putInt(String key, int value) { tag.putInt(key, value); }
    @Override public void putLong(String key, long value) { tag.putLong(key, value); }
    @Override public void putFloat(String key, float value) { tag.putFloat(key, value); }
    @Override public void putDouble(String key, double value) { tag.putDouble(key, value); }
    @Override public void putString(String key, String value) { tag.putString(key, value); }
    @Override public void putIntArray(String key, int[] value) { tag.putIntArray(key, value); }
    @Override public void discard(String key) { tag.remove(key); }
    @Override public boolean isEmpty() { return tag.isEmpty(); }

    @Override
    public ValueOutput child(String key) {
        CompoundTag child = new CompoundTag();
        tag.put(key, child);
        return new TagValueOutput(registries, ops, child);
    }
}
