package industrialnexus.extremereactors.mekanism;

import industrialnexus.extremereactors.machine.Tank;
import mekanism.api.chemical.ChemicalResource;
import mekanism.api.recipes.RotaryRecipe;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The vapor tank of a reactor, seen as a tank of the chemical that Mekanism's Rotary Condensentrator makes of the vapor. Only
 * loaded when Mekanism is installed.
 */
record Chemicals(MekanismPortEntity port) implements ResourceHandler<ChemicalResource> {
    static final BlockCapability<ResourceHandler<ChemicalResource>, @Nullable Direction> CAPABILITY =
            BlockCapability.createSided(ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler"), ResourceHandler.asClass());

    /** So much fluid makes so much of the chemical; smaller amounts cannot be converted. */
    private record Conversion(int fluid, ChemicalResource chemical, int amount) {
    }

    private static final Map<Fluid, Optional<Conversion>> KNOWN = new HashMap<>();
    /** The recipes that {@link #KNOWN} is about; there is a new manager after each reload. */
    private static WeakReference<RecipeManager> knownFrom = new WeakReference<>(null);

    private @Nullable Conversion conversion(Tank tank) {
        if (tank.amount() <= 0 || !Mekanism.works()) {
            return null;
        }
        RecipeManager recipes = port.world().getServer().getRecipeManager();
        if (!knownFrom.refersTo(recipes)) {
            KNOWN.clear();
            knownFrom = new WeakReference<>(recipes);
        }
        return KNOWN.computeIfAbsent(tank.fluid(), fluid -> find(recipes, fluid)).orElse(null);
    }

    private static Optional<Conversion> find(RecipeManager recipes, Fluid fluid) {
        try {
            FluidStack stack = new FluidStack(fluid, Integer.MAX_VALUE);
            for (RecipeHolder<?> holder : recipes.getRecipes()) {
                if ((Object) holder.value() instanceof RotaryRecipe recipe && recipe.hasFluidToChemical()) {
                    int needed = recipe.getFluidInput().getNeededAmount(stack);
                    if (needed > 0) {
                        var made = recipe.getChemicalOutput(stack.copyWithAmount(needed));
                        return Optional.of(new Conversion(needed, ChemicalResource.of(made), made.amount()));
                    }
                }
            }
        } catch (LinkageError e) {
            Mekanism.failed(e);
        }
        return Optional.empty();
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public ChemicalResource getResource(int index) {
        Tank tank = port.vapor();
        Conversion conversion = tank == null ? null : conversion(tank);
        return conversion == null ? ChemicalResource.EMPTY : conversion.chemical;
    }

    @Override
    public long getAmountAsLong(int index) {
        Tank tank = port.vapor();
        Conversion conversion = tank == null ? null : conversion(tank);
        return conversion == null ? 0 : (long) (tank.amount() / conversion.fluid) * conversion.amount;
    }

    @Override
    public long getCapacityAsLong(int index, ChemicalResource resource) {
        Tank tank = port.vapor();
        if (tank == null) {
            return 0;
        }
        Conversion conversion = conversion(tank);
        return conversion == null ? tank.capacity() : (long) (tank.capacity() / conversion.fluid) * conversion.amount;
    }

    @Override
    public boolean isValid(int index, ChemicalResource resource) {
        return false;
    }

    @Override
    public int insert(int index, ChemicalResource resource, int amount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public int extract(int index, ChemicalResource resource, int amount, TransactionContext transaction) {
        Tank tank = port.vapor();
        Conversion conversion = tank == null ? null : conversion(tank);
        if (conversion == null || !conversion.chemical.equals(resource)) {
            return 0;
        }
        int times = Math.min(amount / conversion.amount, tank.amount() / conversion.fluid);
        if (times <= 0) {
            return 0;
        }
        // The tank holds a multiple of what one conversion needs, so all of it comes out.
        tank.extract(0, tank.getResource(0), times * conversion.fluid, transaction);
        return times * conversion.amount;
    }
}
