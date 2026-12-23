package com.buuz135.industrial.plugin.jei;

import industrialnexus.neo.neoforge.fluids.FluidStack;
import mezz.jei.api.forge.ForgeTypes;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import net.minecraft.world.level.material.Fluid;

import java.util.List;

/** Fluids in the form that JEI uses on this mod loader. Forge's fluids have no components, so those are not shown. */
public final class JeiFluids {
    public static final IIngredientTypeWithSubtypes<Fluid, net.minecraftforge.fluids.FluidStack> TYPE = ForgeTypes.FLUID_STACK;

    private JeiFluids() {}

    public static net.minecraftforge.fluids.FluidStack of(FluidStack stack) { return new net.minecraftforge.fluids.FluidStack(stack.getFluid(), stack.getAmount()); }

    public static List<net.minecraftforge.fluids.FluidStack> of(List<FluidStack> stacks) { return stacks.stream().map(JeiFluids::of).toList(); }

    public static List<net.minecraftforge.fluids.FluidStack> of(FluidStack[] stacks) { return of(List.of(stacks)); }

    public static long amount(long millibuckets) { return millibuckets; }
}
