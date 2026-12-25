package industrialnexus.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

/** Saved data to read. A value that is missing or has another type counts as absent. */
public interface ValueInput {
    /** What is read, for methods of the game that know only compounds. */
    CompoundTag tag();
    HolderLookup.Provider lookup();
    <T> Optional<T> read(String key, Codec<T> codec);
    <T> Optional<T> read(MapCodec<T> codec);
    Optional<ValueInput> child(String key);
    ValueInput childOrEmpty(String key);
    Optional<Number> getNumber(String key);
    Optional<String> getString(String key);
    Optional<int[]> getIntArray(String key);
    default Optional<Integer> getInt(String key) { return getNumber(key).map(Number::intValue); }
    default Optional<Long> getLong(String key) { return getNumber(key).map(Number::longValue); }
    default boolean getBooleanOr(String key, boolean other) { return getNumber(key).map(n -> n.byteValue() != 0).orElse(other); }
    default byte getByteOr(String key, byte other) { return getNumber(key).map(Number::byteValue).orElse(other); }
    default int getShortOr(String key, short other) { return getNumber(key).map(Number::shortValue).orElse(other); }
    default int getIntOr(String key, int other) { return getInt(key).orElse(other); }
    default long getLongOr(String key, long other) { return getLong(key).orElse(other); }
    default float getFloatOr(String key, float other) { return getNumber(key).map(Number::floatValue).orElse(other); }
    default double getDoubleOr(String key, double other) { return getNumber(key).map(Number::doubleValue).orElse(other); }
    default String getStringOr(String key, String other) { return getString(key).orElse(other); }
}
