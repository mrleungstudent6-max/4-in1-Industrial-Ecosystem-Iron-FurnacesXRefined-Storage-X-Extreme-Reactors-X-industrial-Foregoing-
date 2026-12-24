package industrialnexus.older;

import org.jetbrains.annotations.Nullable;

public final class AttachmentAccess {
    private AttachmentAccess() {}

    public static @Nullable Object get(AttachmentType<?> type, Object holder) { return type.values.get(holder); }

    @SuppressWarnings("unchecked")
    public static @Nullable Object set(AttachmentType type, Object holder, @Nullable Object value) { return value == null ? type.values.remove(holder) : type.values.put(holder, value); }
}
