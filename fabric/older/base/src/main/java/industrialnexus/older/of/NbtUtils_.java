package industrialnexus.older.of;

import net.minecraft.SharedConstants;
import net.minecraft.nbt.CompoundTag;

public final class NbtUtils_ {
    private NbtUtils_() {}

    public static CompoundTag addCurrentDataVersion(CompoundTag tag) {
        tag.putInt("DataVersion", SharedConstants.getCurrentVersion().getWorldVersion());
        return tag;
    }
}
