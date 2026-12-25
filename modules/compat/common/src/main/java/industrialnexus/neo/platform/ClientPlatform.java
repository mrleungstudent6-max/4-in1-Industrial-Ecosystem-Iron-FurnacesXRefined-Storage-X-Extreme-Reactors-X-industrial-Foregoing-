package industrialnexus.neo.platform;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.RenderType;
import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;

/** The part of {@link Platform} that only exists on clients. */
public interface ClientPlatform {
    BakedModel standaloneModel(ResourceLocation id);

    /** How a fluid of any mod looks. */
    IClientFluidTypeExtensions fluid(Fluid fluid);

    void renderLayer(Block block, RenderType layer);

    void renderLayer(Fluid fluid, RenderType layer);

    static ClientPlatform get() { return Holder.INSTANCE; }

    final class Holder {
        private static final ClientPlatform INSTANCE = Services.load(ClientPlatform.class);

        private Holder() {}
    }
}
