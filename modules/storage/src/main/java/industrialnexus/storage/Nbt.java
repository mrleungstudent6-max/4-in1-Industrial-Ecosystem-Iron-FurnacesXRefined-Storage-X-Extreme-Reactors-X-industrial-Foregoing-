package industrialnexus.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

import java.util.Optional;
import java.util.Set;

/** Reads values of a compound that may not be there. Minecraft has methods for that from 1.21.5 on. */
public final class Nbt {
    private Nbt() {
    }

    private static boolean number(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC);
    }

    public static boolean getBooleanOr(CompoundTag tag, String key, boolean other) {
        return number(tag, key) ? tag.getBoolean(key) : other;
    }

    public static byte getByteOr(CompoundTag tag, String key, byte other) {
        return number(tag, key) ? tag.getByte(key) : other;
    }

    public static short getShortOr(CompoundTag tag, String key, short other) {
        return number(tag, key) ? tag.getShort(key) : other;
    }

    public static int getIntOr(CompoundTag tag, String key, int other) {
        return number(tag, key) ? tag.getInt(key) : other;
    }

    public static long getLongOr(CompoundTag tag, String key, long other) {
        return number(tag, key) ? tag.getLong(key) : other;
    }

    public static float getFloatOr(CompoundTag tag, String key, float other) {
        return number(tag, key) ? tag.getFloat(key) : other;
    }

    public static double getDoubleOr(CompoundTag tag, String key, double other) {
        return number(tag, key) ? tag.getDouble(key) : other;
    }

    public static String getStringOr(CompoundTag tag, String key, String other) {
        return getString(tag, key).orElse(other);
    }

    public static Optional<String> getString(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_STRING) ? Optional.of(tag.getString(key)) : Optional.empty();
    }

    public static Optional<Integer> getInt(CompoundTag tag, String key) {
        return number(tag, key) ? Optional.of(tag.getInt(key)) : Optional.empty();
    }

    public static Optional<Long> getLong(CompoundTag tag, String key) {
        return number(tag, key) ? Optional.of(tag.getLong(key)) : Optional.empty();
    }

    public static Optional<int[]> getIntArray(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_INT_ARRAY) ? Optional.of(tag.getIntArray(key)) : Optional.empty();
    }

    public static Optional<CompoundTag> getCompound(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_COMPOUND) ? Optional.of(tag.getCompound(key)) : Optional.empty();
    }

    /** The compound under the key, or an empty one that is not part of the tag. */
    public static CompoundTag getCompoundOrEmpty(CompoundTag tag, String key) {
        return tag.getCompound(key);
    }

    /** The list under the key whatever it holds, or an empty one that is not part of the tag. */
    public static ListTag getListOrEmpty(CompoundTag tag, String key) {
        return tag.get(key) instanceof ListTag list ? list : new ListTag();
    }

    public static Set<String> keySet(CompoundTag tag) {
        return tag.getAllKeys();
    }

    public static <T> Optional<T> read(CompoundTag tag, String key, Codec<T> codec) {
        return read(tag, key, codec, NbtOps.INSTANCE);
    }

    public static <T> Optional<T> read(CompoundTag tag, String key, Codec<T> codec, DynamicOps<Tag> ops) {
        Tag value = tag.get(key);
        return value == null ? Optional.empty() : codec.parse(ops, value).result();
    }

    public static <T> void store(CompoundTag tag, String key, Codec<T> codec, T value) {
        store(tag, key, codec, NbtOps.INSTANCE, value);
    }

    public static <T> void store(CompoundTag tag, String key, Codec<T> codec, DynamicOps<Tag> ops, T value) {
        tag.put(key, codec.encodeStart(ops, value).getOrThrow());
    }
}
