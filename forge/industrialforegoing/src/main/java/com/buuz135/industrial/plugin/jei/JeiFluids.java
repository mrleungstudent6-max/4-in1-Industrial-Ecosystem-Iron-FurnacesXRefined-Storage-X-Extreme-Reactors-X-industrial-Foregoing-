package com.buuz135.industrial.plugin.jei;

import industrialnexus.neo.neoforge.fluids.FluidStack;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import net.minecraft.world.level.material.Fluid;

import java.util.List;

/** Fluids in the form that JEI uses on this mod loader. There is no JEI for Forge 26.4 yet, so its name for Forge's fluids is not used: nothing asks for this without JEI. */
public final class JeiFluids {
    public static final IIngredientTypeWithSubtypes<Fluid, FluidStack> TYPE = new IIngredientTypeWithSubtypes<>() {
        @Override
        public Class<? extends FluidStack> getIngredientClass() { return FluidStack.class; }

        @Override
        public Class<? extends Fluid> getIngredientBaseClass() { return Fluid.class; }

        @Override
        public Fluid getBase(FluidStack ingredient) { return ingredient.getFluid(); }
    };

    private JeiFluids() {}

    public static FluidStack of(FluidStack stack) { return stack; }

    public static List<FluidStack> of(List<FluidStack> stacks) { return stacks; }

    public static long amount(long millibuckets) { return millibuckets; }
}
