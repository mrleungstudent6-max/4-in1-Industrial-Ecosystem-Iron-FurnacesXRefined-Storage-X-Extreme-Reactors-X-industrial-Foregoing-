package mekanism.api.recipes;

import mekanism.api.chemical.ChemicalStackTemplate;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import net.neoforged.neoforge.fluids.FluidStack;

public abstract class RotaryRecipe {
    public abstract boolean hasFluidToChemical();

    public abstract FluidStackIngredient getFluidInput();

    public abstract ChemicalStackTemplate getChemicalOutput(FluidStack input);
}
