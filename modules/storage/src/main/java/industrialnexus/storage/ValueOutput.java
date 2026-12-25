package industrialnexus.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.Nullable;

/** Data to save. */
public interface ValueOutput {
    HolderLookup.Provider lookup();
    /** Where it goes, for methods of the game that know only compounds. */
    CompoundTag tag();
    <T> void store(String key, Codec<T> codec, T value);
    <T> void store(MapCodec<T> codec, T value);
    default <T> void storeNullable(String key, Codec<T> codec, @Nullable T value) { if (value != null) store(key, codec, value); }
    void putBoolean(String key, boolean value);
    void putByte(String key, byte value);
    void putShort(String key, short value);
    void putInt(String key, int value);
    void putLong(String key, long value);
    void putFloat(String key, float value);
    void putDouble(String key, double value);
    void putString(String key, String value);
    void putIntArray(String key, int[] value);
    ValueOutput child(String key);
    void discard(String key);
    boolean isEmpty();
}
