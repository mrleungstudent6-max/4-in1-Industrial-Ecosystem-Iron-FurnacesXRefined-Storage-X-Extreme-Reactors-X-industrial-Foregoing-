package industrialnexus.older;

import net.fabricmc.fabric.api.rendering.data.v1.RenderAttachmentBlockEntity;
import org.jetbrains.annotations.Nullable;

/** What the renderer gets to know about a block entity. A mixin adds this to all of them. */
public interface RenderDataBlockEntity extends RenderAttachmentBlockEntity {
    default @Nullable Object getRenderData() { return null; }

    @Override
    default @Nullable Object getRenderAttachmentData() { return getRenderData(); }
}
