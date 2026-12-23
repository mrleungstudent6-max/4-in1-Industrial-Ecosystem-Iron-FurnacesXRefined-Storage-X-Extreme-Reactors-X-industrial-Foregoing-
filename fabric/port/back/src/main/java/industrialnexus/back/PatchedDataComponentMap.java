package industrialnexus.back;

import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

public final class PatchedDataComponentMap extends DataComponentMap {
    public PatchedDataComponentMap(DataComponentMap from) { super(from.isEmpty() ? null : from.tag.copy()); }

    private PatchedDataComponentMap(@Nullable CompoundTag tag) { super(tag); }

    public static PatchedDataComponentMap fromPatch(DataComponentMap base, DataComponentPatch patch) {
        PatchedDataComponentMap map = new PatchedDataComponentMap(base);
        map.applyPatch(patch);
        return map;
    }

    public <T> @Nullable T set(DataComponentType<? super T> type, @Nullable T value) {
        @SuppressWarnings("unchecked")
        T before = (T) get(type);
        if (tag == null) tag = new CompoundTag();
        type.write(tag, value, false);
        if (tag.isEmpty()) tag = null;
        return before;
    }

    public <T> @Nullable T remove(DataComponentType<? extends T> type) { return remove0(type); }

    private <T> @Nullable T remove0(DataComponentType<T> type) { return set(type, null); }

    public void applyPatch(DataComponentPatch patch) {
        if (patch.isEmpty()) return;
        if (tag == null) tag = new CompoundTag();
        tag.merge(patch.tag().copy());
    }

    public void setAll(DataComponentMap map) {
        if (map.isEmpty()) return;
        if (tag == null) tag = new CompoundTag();
        tag.merge(map.tag.copy());
    }

    public DataComponentPatch asPatch() { return isEmpty() ? DataComponentPatch.EMPTY : new DataComponentPatch(tag.copy()); }

    public PatchedDataComponentMap copy() { return new PatchedDataComponentMap(isEmpty() ? null : tag.copy()); }
}
