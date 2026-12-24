package industrialnexus.older.of;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class ItemRenderer_ {
    private ItemRenderer_() {}

    public static void renderStatic(ItemRenderer renderer, ItemStack stack, ItemTransforms.TransformType how, int light, int overlay, PoseStack pose, MultiBufferSource buffers, @Nullable Level level, int seed) {
        renderer.renderStatic(stack, how, light, overlay, pose, buffers, seed);
    }
}
