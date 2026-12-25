package industrialnexus.neo.forge.client;

import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import industrialnexus.neo.platform.ClientPlatform;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class ForgeClientPlatform implements ClientPlatform {
    @Override
    public BakedModel standaloneModel(ResourceLocation id) { return ExtraModels.get(id); }

    @Override
    public IClientFluidTypeExtensions fluid(Fluid fluid) { return new Looks.Foreign(fluid); }

    @Override
    @SuppressWarnings("removal")
    public void renderLayer(Block block, RenderType layer) { ItemBlockRenderTypes.setRenderLayer(block, layer); }

    @Override
    @SuppressWarnings("removal")
    public void renderLayer(Fluid fluid, RenderType layer) { ItemBlockRenderTypes.setRenderLayer(fluid, layer); }
}
