package industrialnexus.storage;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.stream.IntStream;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.slf4j.Logger;

/** Reads from a compound. */
public final class TagValueInput implements ValueInput {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final HolderLookup.Provider registries;
    private final DynamicOps<Tag> ops;
    private final CompoundTag tag;

    private TagValueInput(HolderLookup.Provider registries, DynamicOps<Tag> ops, CompoundTag tag) {
        this.registries = registries;
        this.ops = ops;
        this.tag = tag;
    }

    public static ValueInput create(HolderLookup.Provider registries, CompoundTag tag) {
        return new TagValueInput(registries, registries.createSerializationContext(NbtOps.INSTANCE), tag);
    }

    private static <T> Optional<T> result(String key, DataResult<T> result) {
        result.error().ifPresent(e -> LOGGER.warn("Could not read all of the saved value '{}': {}", key, e.message()));
        return result.resultOrPartial();
    }

    private ValueInput of(CompoundTag child) { return new TagValueInput(registries, ops, child); }

    @Override public CompoundTag tag() { return tag; }
    @Override public HolderLookup.Provider lookup() { return registries; }

    @Override
    public <T> Optional<T> read(String key, Codec<T> codec) {
        Tag value = tag.get(key);
        return value == null ? Optional.empty() : result(key, codec.parse(ops, value));
    }

    @Override public <T> Optional<T> read(MapCodec<T> codec) { return result("", codec.decoder().parse(ops, tag)); }

    @Override public Optional<ValueInput> child(String key) { return tag.get(key) instanceof CompoundTag child ? Optional.of(of(child)) : Optional.empty(); }

    @Override public ValueInput childOrEmpty(String key) { return child(key).orElseGet(() -> of(new CompoundTag())); }

    @Override
    public Optional<Number> getNumber(String key) {
        Tag value = tag.get(key);
        return value == null ? Optional.empty() : NbtOps.INSTANCE.getNumberValue(value).result();
    }

    @Override
    public Optional<String> getString(String key) {
        Tag value = tag.get(key);
        return value == null ? Optional.empty() : NbtOps.INSTANCE.getStringValue(value).result();
    }

    @Override
    public Optional<int[]> getIntArray(String key) {
        Tag value = tag.get(key);
        return value == null ? Optional.empty() : NbtOps.INSTANCE.getIntStream(value).result().map(IntStream::toArray);
    }
}
