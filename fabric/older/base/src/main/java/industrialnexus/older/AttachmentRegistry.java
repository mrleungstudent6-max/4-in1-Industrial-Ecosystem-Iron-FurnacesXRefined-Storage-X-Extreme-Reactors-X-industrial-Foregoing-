package industrialnexus.older;

public final class AttachmentRegistry {
    private AttachmentRegistry() {}

    public static <T> AttachmentRegistry$Builder<T> builder() { return new AttachmentRegistry$Builder<>(); }
}
