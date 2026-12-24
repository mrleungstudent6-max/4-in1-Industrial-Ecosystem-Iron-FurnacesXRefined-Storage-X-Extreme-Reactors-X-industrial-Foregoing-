package industrialnexus.neo.platform;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

/** The part of {@link Platform} that only exists on clients. */
public interface ClientPlatform {
    <T> @Nullable T standaloneModel(StandaloneModelKey<T> key);

    /** How a fluid of any mod looks. */
    IClientFluidTypeExtensions fluid(Fluid fluid);

    void renderLayer(Block block, ChunkSectionLayer layer);

    void renderLayer(Fluid fluid, ChunkSectionLayer layer);

    static ClientPlatform get() { return Holder.INSTANCE; }

    final class Holder {
        private static final ClientPlatform INSTANCE = Services.load(ClientPlatform.class);

        private Holder() {}
    }
}
