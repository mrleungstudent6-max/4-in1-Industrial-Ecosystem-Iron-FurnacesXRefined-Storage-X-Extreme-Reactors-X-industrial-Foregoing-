package industrialnexus.back.of;

import java.util.function.Consumer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;

@SuppressWarnings({"unchecked", "rawtypes", "UnstableApiUsage"})
public final class AttachmentRegistry_ {
    private AttachmentRegistry_() {}

    public static AttachmentType create(ResourceLocation id, Consumer change) {
        AttachmentRegistry.Builder builder = AttachmentRegistry.builder();
        change.accept(builder);
        return builder.buildAndRegister(id);
    }
}
