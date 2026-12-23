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

/** How fluids and items look, for both sides. */
public final class Looks {
    public static final Map<Item, net.minecraftforge.client.extensions.common.IClientItemExtensions> ITEMS = new IdentityHashMap<>();

    private Looks() {}

    static net.minecraftforge.client.extensions.common.IClientItemExtensions forge(industrialnexus.neo.neoforge.client.extensions.common.IClientItemExtensions look) {
        return new net.minecraftforge.client.extensions.common.IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() { return look.getCustomRenderer(); }
        };
    }

    /** Forge asks for this while the fluid is registered, but only uses it later. */
    public static net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions forge(Fluid fluid) {
        return new net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions() {
            private IClientFluidTypeExtensions look() { return IClientFluidTypeExtensions.of(fluid); }

            @Override
            public ResourceLocation getStillTexture() { return look().getStillTexture(); }

            @Override
            public ResourceLocation getFlowingTexture() { return look().getFlowingTexture(); }

            @Override
            public ResourceLocation getOverlayTexture() { return look().getOverlayTexture(); }

            @Override
            public int getTintColor() { return look().getTintColor(); }

            @Override
            public int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos) { return look().getTintColor(state, level, pos); }
        };
    }

    /** The look of a fluid of vanilla or of another mod. */
    record Foreign(Fluid fluid) implements IClientFluidTypeExtensions {
        private net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions look() { return net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions.of(fluid); }

        @Override
        public ResourceLocation getStillTexture() { return look().getStillTexture(); }

        @Override
        public ResourceLocation getFlowingTexture() { return look().getFlowingTexture(); }

        @Override
        public ResourceLocation getOverlayTexture() { return look().getOverlayTexture(); }

        @Override
        public int getTintColor() { return look().getTintColor(); }

        @Override
        public int getTintColor(FluidStack stack) { return look().getTintColor(); }

        @Override
        public int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos) { return look().getTintColor(state, level, pos); }
    }
}
