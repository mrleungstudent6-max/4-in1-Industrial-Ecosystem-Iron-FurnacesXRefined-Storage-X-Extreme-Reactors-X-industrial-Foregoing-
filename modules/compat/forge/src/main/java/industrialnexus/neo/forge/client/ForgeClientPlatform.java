package industrialnexus.neo.forge.client;

import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import industrialnexus.neo.platform.ClientPlatform;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

public final class ForgeClientPlatform implements ClientPlatform {
    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable T standaloneModel(StandaloneModelKey<T> key) { return (T) ExtraModels.baked.get(key); }

    @Override
    public IClientFluidTypeExtensions fluid(Fluid fluid) { return new Looks.Foreign(fluid); }

    @Override
    @SuppressWarnings("removal")
    public void renderLayer(Block block, ChunkSectionLayer layer) { ItemBlockRenderTypes.setRenderLayer(block, layer); }

    @Override
    @SuppressWarnings("removal")
    public void renderLayer(Fluid fluid, ChunkSectionLayer layer) { ItemBlockRenderTypes.setRenderLayer(fluid, layer); }
}
