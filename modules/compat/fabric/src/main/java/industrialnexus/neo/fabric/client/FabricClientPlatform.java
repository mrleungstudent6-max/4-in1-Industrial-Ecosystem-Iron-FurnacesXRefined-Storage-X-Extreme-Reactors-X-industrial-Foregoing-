package industrialnexus.neo.fabric.client;

import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.client.rendering.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import industrialnexus.neo.neoforge.fluids.FluidStack;
import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.neo.ext.client.ClientHooks;
import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import industrialnexus.neo.platform.ClientPlatform;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

public final class FabricClientPlatform implements ClientPlatform {
    private static final Map<StandaloneModelKey<?>, ExtraModelKey<?>> KEYS = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    static <T> ExtraModelKey<T> key(StandaloneModelKey<T> key) { return (ExtraModelKey<T>) KEYS.computeIfAbsent(key, k -> ExtraModelKey.create(k::toString)); }

    @Override
    public <T> @Nullable T standaloneModel(StandaloneModelKey<T> key) { return Minecraft.getInstance().getModelManager().getModel(key(key)); }

    @Override
    public IClientFluidTypeExtensions fluid(Fluid fluid) { return new Look(fluid); }

    @Override
    public void renderLayer(Block block, ChunkSectionLayer layer) { BlockRenderLayerMap.putBlock(block, layer); }

    @Override
    public void renderLayer(Fluid fluid, ChunkSectionLayer layer) { BlockRenderLayerMap.putFluid(fluid, layer); }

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
        public int getTintColor(FluidStack stack) {
            var own = ClientHooks.FLUID_TYPES.get(fluid.getFluidType());
            return own != null ? own.getTintColor(stack) : FluidVariantRendering.getColor(FluidVariant.of(fluid, stack.getComponentsPatch())) | 0xFF000000;
        }

        @Override
        public int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos) {
            var handler = FluidRenderHandlerRegistry.INSTANCE.get(fluid);
            return handler == null ? -1 : handler.getFluidColor(level, pos, state) | 0xFF000000;
        }
    }
}
