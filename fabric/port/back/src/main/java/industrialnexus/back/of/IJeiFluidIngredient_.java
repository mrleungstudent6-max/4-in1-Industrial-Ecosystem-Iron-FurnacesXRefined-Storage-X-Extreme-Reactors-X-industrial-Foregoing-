package industrialnexus.back.of;

import industrialnexus.back.JeiFluid;
import java.util.Optional;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.level.material.Fluid;

public final class IJeiFluidIngredient_ {
    private IJeiFluidIngredient_() {}

    public static Fluid impl_getFluid(IJeiFluidIngredient fluid) { return ((JeiFluid) fluid).getFluidVariant().getFluid(); }

    public static Optional impl_getTag(IJeiFluidIngredient fluid) { return Optional.ofNullable(((JeiFluid) fluid).getFluidVariant().copyNbt()); }

    public static FluidVariant getFluidVariant(IJeiFluidIngredient fluid) { return FluidVariant.of(fluid.getFluid(), fluid.getTag().orElse(null)); }
}
