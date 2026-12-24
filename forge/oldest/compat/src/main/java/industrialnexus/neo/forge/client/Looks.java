package industrialnexus.neo.forge.client;

import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.neo.neoforge.fluids.FluidStack;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraftforge.client.IItemRenderProperties;
import net.minecraftforge.fluids.FluidAttributes;

/** How fluids and items look, for both sides. */
public final class Looks {
    public static final Map<Item, IItemRenderProperties> ITEMS = new IdentityHashMap<>();

    private Looks() {}

    static IItemRenderProperties forge(industrialnexus.neo.neoforge.client.extensions.common.IClientItemExtensions look) {
        return new IItemRenderProperties() {
            @Override
            public BlockEntityWithoutLevelRenderer getItemStackRenderer() { return look.getCustomRenderer(); }
        };
    }

    /** What is known of the fluid may change after Forge asked for this, so it is only looked up when used. */
    public static FluidAttributes forge(FluidAttributes.Builder like, Fluid fluid) { return new Ours(like, fluid); }

    private static final class Ours extends FluidAttributes {
        private final Fluid fluid;

        Ours(Builder like, Fluid fluid) {
            super(like, fluid);
            this.fluid = fluid;
        }

        private IClientFluidTypeExtensions look() { return IClientFluidTypeExtensions.of(fluid); }

        @Override
        public ResourceLocation getStillTexture() { return look().getStillTexture(); }

        @Override
        public ResourceLocation getFlowingTexture() { return look().getFlowingTexture(); }

        @Override
        public ResourceLocation getOverlayTexture() { return look().getOverlayTexture(); }

        @Override
        public int getColor() { return look().getTintColor(); }

        @Override
        public int getColor(BlockAndTintGetter level, BlockPos pos) { return look().getTintColor(level.getFluidState(pos), level, pos); }
    }

    /** The look of a fluid of vanilla or of another mod. */
    record Foreign(Fluid fluid) implements IClientFluidTypeExtensions {
        private FluidAttributes look() { return fluid.getAttributes(); }

        @Override
        public ResourceLocation getStillTexture() { return look().getStillTexture(); }

        @Override
        public ResourceLocation getFlowingTexture() { return look().getFlowingTexture(); }

        @Override
        public ResourceLocation getOverlayTexture() { return look().getOverlayTexture(); }

        @Override
        public int getTintColor() { return look().getColor(); }

        @Override
        public int getTintColor(FluidStack stack) { return look().getColor(); }

        @Override
        public int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos) { return look().getColor(level, pos); }
    }
}
