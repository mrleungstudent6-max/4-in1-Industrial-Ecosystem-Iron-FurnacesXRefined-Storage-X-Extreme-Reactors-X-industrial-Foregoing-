package industrialnexus.back;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

public class DataComponentMap {
    public static final DataComponentMap EMPTY = new DataComponentMap(null);
    protected @Nullable CompoundTag tag;

    DataComponentMap(@Nullable CompoundTag tag) { this.tag = tag; }

    public @Nullable CompoundTag tag() { return tag; }

    public <T> @Nullable T get(DataComponentType<T> type) { return type.read(tag); }

    public boolean has(DataComponentType<?> type) { return get(type) != null; }

    public boolean isEmpty() { return tag == null || tag.isEmpty(); }

    @Override
    public boolean equals(Object o) { return o instanceof DataComponentMap m && (isEmpty() ? m.isEmpty() : tag.equals(m.tag)); }

    @Override
    public int hashCode() { return isEmpty() ? 0 : tag.hashCode(); }

    @Override
    public String toString() { return String.valueOf(tag); }

    public static Builder builder() { return new Builder(); }

    public static final class Builder {
        private final Map<DataComponentType<?>, Object> values = new HashMap<>();

        public <T> Builder set(DataComponentType<T> type, @Nullable T value) {
            if (value == null) values.remove(type);
            else values.put(type, value);
            return this;
        }

        public Map<DataComponentType<?>, Object> values() { return values; }

        public DataComponentMap build() { return values.isEmpty() ? EMPTY : new DataComponentMap(Components.write(values, new CompoundTag())); }
    }
}
