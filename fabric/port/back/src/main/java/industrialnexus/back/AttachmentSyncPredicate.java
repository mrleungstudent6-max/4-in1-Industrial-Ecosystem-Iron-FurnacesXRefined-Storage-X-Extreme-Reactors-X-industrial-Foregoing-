package industrialnexus.back;

public final class AttachmentSyncPredicate {
    private static final AttachmentSyncPredicate ALL = new AttachmentSyncPredicate();

    private AttachmentSyncPredicate() {}

    public static AttachmentSyncPredicate all() { return ALL; }
}
