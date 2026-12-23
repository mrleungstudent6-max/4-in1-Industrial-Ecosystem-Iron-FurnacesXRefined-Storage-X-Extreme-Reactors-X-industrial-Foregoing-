package com.buuz135.industrial.plugin.jei;

import industrialnexus.neo.neoforge.fluids.FluidStack;
import mezz.jei.api.fabric.constants.FabricTypes;
import mezz.jei.api.fabric.ingredients.fluids.IJeiFluidIngredient;
import mezz.jei.api.ingredients.IIngredientTypeWithSubtypes;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.level.material.Fluid;

import java.util.List;

/** Fluids in the form that JEI uses on this mod loader. */
public final class JeiFluids {
    public static final IIngredientTypeWithSubtypes<Fluid, IJeiFluidIngredient> TYPE = FabricTypes.FLUID_STACK;

    private record Entry(FluidVariant getFluidVariant, long getAmount) implements IJeiFluidIngredient {}

    private JeiFluids() {}

    public static IJeiFluidIngredient of(FluidStack stack) { return new Entry(FluidVariant.of(stack.getFluid(), stack.getComponentsPatch()), amount(stack.getAmount())); }

    public static List<IJeiFluidIngredient> of(List<FluidStack> stacks) { return stacks.stream().map(JeiFluids::of).toList(); }

    public static List<IJeiFluidIngredient> of(FluidStack[] stacks) { return of(List.of(stacks)); }

    public static long amount(long millibuckets) { return millibuckets * 81; }
}
