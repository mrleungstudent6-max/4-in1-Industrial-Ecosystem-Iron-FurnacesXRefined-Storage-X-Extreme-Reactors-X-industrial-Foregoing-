package com.buuz135.industrial.plugin.jei;

import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import mezz.jei.api.neoforge.NeoForgeTypes;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** Fluids in the form that JEI uses on this mod loader. */
public final class JeiFluids {
    public static final IIngredientTypeWithSubtypes<Fluid, FluidStack> TYPE = NeoForgeTypes.FLUID_STACK;

    private JeiFluids() {}

    public static FluidStack of(FluidStack stack) { return stack; }

    public static List<FluidStack> of(List<FluidStack> stacks) { return stacks; }

    public static long amount(long millibuckets) { return millibuckets; }
}
