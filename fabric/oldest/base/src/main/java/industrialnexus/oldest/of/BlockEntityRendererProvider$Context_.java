package industrialnexus.oldest.of;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;

public final class BlockEntityRendererProvider$Context_ {
    private BlockEntityRendererProvider$Context_() {}

    public static ItemRenderer getItemRenderer(BlockEntityRendererProvider.Context context) { return Minecraft.getInstance().getItemRenderer(); }
}
