package mekanism.api.recipes.ingredients;

import net.minecraft.core.TypedInstance;
import net.minecraft.world.level.material.Fluid;

public final class FluidStackIngredient {
    public int getNeededAmount(TypedInstance<Fluid> instance) {
        throw new AssertionError();
    }
}
