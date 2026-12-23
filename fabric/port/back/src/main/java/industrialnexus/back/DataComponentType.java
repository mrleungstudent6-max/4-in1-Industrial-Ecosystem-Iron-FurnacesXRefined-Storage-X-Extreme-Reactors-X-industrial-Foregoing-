package industrialnexus.back;

import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

import com.google.common.collect.MapMaker;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Something that a stack may have. Everything is in the NBT of the stack: values of the modules are in one compound with
 * the id of the type as their name, and what the game knows itself is where this version of the game has it.
 */
public final class DataComponentType<T> {
    static final String ROOT = "industrialnexus:components";
    private static final String REMOVED = "!";
    private final @Nullable Codec<T> codec;
    private final @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> stream;
    /** Only for what the game knows itself. */
    private final @Nullable Function<CompoundTag, @Nullable T> reader;
    private final @Nullable BiConsumer<CompoundTag, @Nullable T> writer;
    /** Values are never changed, so they need to be read only once. */
    private final Map<Tag, T> known = new MapMaker().weakKeys().makeMap();
    private @Nullable String id;

    private DataComponentType(@Nullable Codec<T> codec, @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> stream, @Nullable Function<CompoundTag, @Nullable T> reader, @Nullable BiConsumer<CompoundTag, @Nullable T> writer) {
        this.codec = codec;
        this.stream = stream;
        this.reader = reader;
        this.writer = writer;
    }

    static <T> DataComponentType<T> vanilla(@Nullable Codec<T> codec, Function<CompoundTag, @Nullable T> reader, BiConsumer<CompoundTag, @Nullable T> writer) { return new DataComponentType<>(codec, null, reader, writer); }

    public static <T> Builder<T> builder() { return new Builder<>(); }

    public @Nullable Codec<T> codec() { return codec; }

    public Codec<T> codecOrThrow() {
        if (codec == null) throw new IllegalStateException(this + " cannot be saved");
        return codec;
    }

    private String id() {
        if (id == null) {
            ResourceLocation key = Components.REGISTRY.getKey(this);
            if (key == null) throw new IllegalStateException("A component is used before it is registered");
            id = key.toString();
        }
        return id;
    }

    @Nullable T read(@Nullable CompoundTag root) {
        if (root == null) return null;
        if (reader != null) return reader.apply(root);
        Tag tag = root.get(ROOT) instanceof CompoundTag c ? c.get(id()) : null;
        if (tag == null) return null;
        T value = known.get(tag);
        if (value == null) {
            value = decode(tag);
            if (value != null) known.put(tag, value);
        }
        return value;
    }

    boolean isRemoved(@Nullable CompoundTag root) { return root != null && reader == null && root.get(ROOT) instanceof CompoundTag c && c.contains(REMOVED + id()); }

    /** Null takes the value away. If there would be one otherwise, a mark is left. */
    void write(CompoundTag root, @Nullable T value, boolean mark) {
        if (writer != null) {
            writer.accept(root, value);
            return;
        }
        CompoundTag all = root.get(ROOT) instanceof CompoundTag c ? c : new CompoundTag();
        all.remove(REMOVED + id());
        if (value == null) {
            all.remove(id());
            if (mark) all.putBoolean(REMOVED + id(), true);
        } else {
            Tag tag = encode(value);
            if (!tag.equals(all.get(id()))) {
                all.put(id(), tag);
                known.put(tag, value);
            }
        }
        if (all.isEmpty()) root.remove(ROOT);
        else root.put(ROOT, all);
    }

    private Tag encode(T value) {
        if (codec != null) return Back.orThrow(codec.encodeStart(RegistryOps.create(NbtOps.INSTANCE, Back.registries()), value));
        FriendlyByteBuf buf = new FriendlyByteBuf(io.netty.buffer.Unpooled.buffer());
        Objects.requireNonNull(stream).encode(RegistryFriendlyByteBuf.of(buf), value);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        return new ByteArrayTag(bytes);
    }

    private @Nullable T decode(Tag tag) {
        if (codec != null) return codec.parse(RegistryOps.create(NbtOps.INSTANCE, Back.registries()), tag).resultOrPartial(message -> Back.LOGGER.warn("Cannot read {}: {}", id(), message)).orElse(null);
        return tag instanceof ByteArrayTag bytes ? Objects.requireNonNull(stream).decode(RegistryFriendlyByteBuf.of(new FriendlyByteBuf(io.netty.buffer.Unpooled.wrappedBuffer(bytes.getAsByteArray())))) : null;
    }

    @Override
    public String toString() { return id == null ? "component" : id; }

    public static final class Builder<T> {
        private @Nullable Codec<T> codec;
        private @Nullable StreamCodec<? super RegistryFriendlyByteBuf, T> stream;

        public Builder<T> persistent(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> networkSynchronized(StreamCodec<? super RegistryFriendlyByteBuf, T> stream) {
            this.stream = stream;
            return this;
        }

        public Builder<T> cacheEncoding() { return this; }

        public DataComponentType<T> build() {
            if (codec == null && stream == null) throw new IllegalStateException("A component needs a codec");
            return new DataComponentType<>(codec, stream, null, null);
        }
    }
}
