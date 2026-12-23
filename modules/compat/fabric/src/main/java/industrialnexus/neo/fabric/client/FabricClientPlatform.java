package industrialnexus.neo.fabric.client;

import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.neo.neoforge.fluids.FluidStack;
import industrialnexus.neo.platform.ClientPlatform;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public final class FabricClientPlatform implements ClientPlatform {
    @Override
    public IClientFluidTypeExtensions fluid(Fluid fluid) { return new Look(fluid); }

    @Override
    public void renderLayer(Block block, RenderType type) { BlockRenderLayerMap.INSTANCE.putBlock(block, type); }

    @Override
    public void renderLayer(net.minecraft.world.level.material.Fluid fluid, RenderType type) { BlockRenderLayerMap.INSTANCE.putFluid(fluid, type); }

    @Override
    public void send(CustomPacketPayload payload) { ClientPlayNetworking.send(payload); }

    /** The look of a fluid as its mod told Fabric. */
    private record Look(Fluid fluid) implements IClientFluidTypeExtensions {
        private @Nullable ResourceLocation texture(int index) {
            var handler = FluidRenderHandlerRegistry.INSTANCE.get(fluid);
            TextureAtlasSprite[] sprites = handler == null ? null : handler.getFluidSprites(null, null, fluid.defaultFluidState());
            return sprites == null || sprites.length <= index || sprites[index] == null ? null : sprites[index].contents().name();
        }
        @Override
        public ResourceLocation getStillTexture() { return texture(0); }
        @Override
        public ResourceLocation getFlowingTexture() { return texture(1); }
        @Override
        public int getTintColor() { return FluidVariantRendering.getColor(FluidVariant.of(fluid)) | 0xFF000000; }
        @Override
        public int getTintColor(FluidStack stack) { return FluidVariantRendering.getColor(FluidVariant.of(fluid, stack.getComponentsPatch())) | 0xFF000000; }
        @Override
        public int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos) {
            var handler = FluidRenderHandlerRegistry.INSTANCE.get(fluid);
            return handler == null ? -1 : handler.getFluidColor(level, pos, state) | 0xFF000000;
        }
    }
}
