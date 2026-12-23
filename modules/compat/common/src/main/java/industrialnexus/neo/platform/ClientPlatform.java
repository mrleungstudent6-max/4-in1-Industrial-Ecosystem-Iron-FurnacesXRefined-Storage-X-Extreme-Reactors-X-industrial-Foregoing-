package industrialnexus.neo.platform;

import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

/** The part of {@link Platform} that only exists on clients. */
public interface ClientPlatform {
    /** The look of a fluid that no bundled mod has. */
    IClientFluidTypeExtensions fluid(Fluid fluid);

    void renderLayer(Block block, RenderType type);

    void renderLayer(net.minecraft.world.level.material.Fluid fluid, RenderType type);

    void send(CustomPacketPayload payload);

    static ClientPlatform get() { return Holder.INSTANCE; }

    final class Holder {
        private static final ClientPlatform INSTANCE = Services.load(ClientPlatform.class);
        private Holder() {}
    }
}
