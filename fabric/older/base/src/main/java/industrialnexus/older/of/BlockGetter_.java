package industrialnexus.older.of;

import net.fabricmc.fabric.api.rendering.data.v1.RenderAttachedBlockView;
import net.fabricmc.fabric.api.rendering.data.v1.RenderAttachmentBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.jetbrains.annotations.Nullable;

public final class BlockGetter_ {
    private BlockGetter_() {}

    public static @Nullable Object getBlockEntityRenderData(BlockGetter level, BlockPos pos) {
        if (level instanceof RenderAttachedBlockView view) return view.getBlockEntityRenderAttachment(pos);
        return level.getBlockEntity(pos) instanceof RenderAttachmentBlockEntity entity ? entity.getRenderAttachmentData() : null;
    }
}
