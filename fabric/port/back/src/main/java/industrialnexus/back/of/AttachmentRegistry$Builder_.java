package industrialnexus.back.of;

import industrialnexus.back.AttachmentSyncPredicate;
import industrialnexus.back.StreamCodec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;

@SuppressWarnings({"rawtypes", "UnstableApiUsage"})
public final class AttachmentRegistry$Builder_ {
    private AttachmentRegistry$Builder_() {}

    /** Fabric does not tell clients about attachments here. The only one that asks for it is the cape of Refined Storage, which its Fabric version never turns on. */
    public static AttachmentRegistry.Builder syncWith(AttachmentRegistry.Builder builder, StreamCodec codec, AttachmentSyncPredicate who) { return builder; }
}
