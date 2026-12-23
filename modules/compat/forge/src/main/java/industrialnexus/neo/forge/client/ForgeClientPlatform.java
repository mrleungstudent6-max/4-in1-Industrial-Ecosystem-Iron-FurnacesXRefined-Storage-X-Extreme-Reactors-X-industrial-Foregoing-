package industrialnexus.neo.forge.client;

import industrialnexus.neo.forge.Network;
import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.neo.platform.ClientPlatform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;

public final class ForgeClientPlatform implements ClientPlatform {
    @Override
    public IClientFluidTypeExtensions fluid(Fluid fluid) { return new Looks.Foreign(fluid); }

    @Override
    @SuppressWarnings("removal")
    public void renderLayer(Block block, RenderType type) { ItemBlockRenderTypes.setRenderLayer(block, type); }

    @Override
    @SuppressWarnings("removal")
    public void renderLayer(Fluid fluid, RenderType type) { ItemBlockRenderTypes.setRenderLayer(fluid, type); }

    @Override
    public void send(CustomPacketPayload payload) {
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) Network.toServer(payload, connection.registryAccess(), connection::send);
    }
}
