package industrialnexus.back;

import org.jetbrains.annotations.Nullable;

public interface DataComponentHolder {
    DataComponentMap getComponents();

    default <T> @Nullable T get(DataComponentType<T> type) { return getComponents().get(type); }

    @SuppressWarnings("unchecked")
    default Object getOrDefault(DataComponentType<?> type, Object other) {
        Object value = get(type);
        return value == null ? other : value;
    }

    default boolean has(DataComponentType<?> type) { return get(type) != null; }
}
