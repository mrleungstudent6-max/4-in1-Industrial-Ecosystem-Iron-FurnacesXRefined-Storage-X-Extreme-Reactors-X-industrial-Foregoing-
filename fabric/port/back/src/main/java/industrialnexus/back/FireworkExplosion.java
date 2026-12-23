package industrialnexus.back;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.nbt.CompoundTag;

public record FireworkExplosion(Shape shape, IntList colors, IntList fadeColors, boolean hasTrail, boolean hasTwinkle) {
    /** In the order of the numbers in the NBT. */
    public enum Shape { SMALL_BALL, LARGE_BALL, STAR, CREEPER, BURST }

    static FireworkExplosion read(CompoundTag tag) {
        int type = tag.getByte("Type");
        return new FireworkExplosion(Shape.values()[type < 0 || type >= Shape.values().length ? 0 : type], new IntArrayList(tag.getIntArray("Colors")), new IntArrayList(tag.getIntArray("FadeColors")), tag.getBoolean("Trail"), tag.getBoolean("Flicker"));
    }

    CompoundTag write() {
        CompoundTag tag = new CompoundTag();
        tag.putByte("Type", (byte) shape.ordinal());
        tag.putIntArray("Colors", colors.toIntArray());
        tag.putIntArray("FadeColors", fadeColors.toIntArray());
        tag.putBoolean("Trail", hasTrail);
        tag.putBoolean("Flicker", hasTwinkle);
        return tag;
    }
}
