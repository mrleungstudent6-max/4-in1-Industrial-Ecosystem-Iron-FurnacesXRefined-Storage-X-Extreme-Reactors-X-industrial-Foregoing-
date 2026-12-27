package industrialnexus.models.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import org.jspecify.annotations.Nullable;

/** Draws a layer of an item by itself. */
public interface SpecialModelRenderer<T> {
    void render(@Nullable T argument, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay, boolean foil);
}
