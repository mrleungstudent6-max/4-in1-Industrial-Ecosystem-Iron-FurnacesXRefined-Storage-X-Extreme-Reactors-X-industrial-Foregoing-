package industrialnexus.extremereactors;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Optional;

/** Reads saved values that may not be there. */
public final class Nbt {
    private Nbt() {
    }

    private static boolean has(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_ANY_NUMERIC);
    }

    public static int getInt(CompoundTag tag, String key, int other) {
        return has(tag, key) ? tag.getInt(key) : other;
    }

    public static float getFloat(CompoundTag tag, String key, float other) {
        return has(tag, key) ? tag.getFloat(key) : other;
    }

    public static double getDouble(CompoundTag tag, String key, double other) {
        return has(tag, key) ? tag.getDouble(key) : other;
    }

    public static boolean getBoolean(CompoundTag tag, String key, boolean other) {
        return has(tag, key) ? tag.getBoolean(key) : other;
    }

    public static String getString(CompoundTag tag, String key, String other) {
        return string(tag, key).orElse(other);
    }

    public static Optional<String> string(CompoundTag tag, String key) {
        return tag.contains(key, Tag.TAG_STRING) ? Optional.of(tag.getString(key)) : Optional.empty();
    }

    /** The two corners of a box, when they are there. */
    public static Optional<int[]> box(CompoundTag tag) {
        int[] box = tag.getIntArray("box");
        return box.length == 6 ? Optional.of(box) : Optional.empty();
    }
}
