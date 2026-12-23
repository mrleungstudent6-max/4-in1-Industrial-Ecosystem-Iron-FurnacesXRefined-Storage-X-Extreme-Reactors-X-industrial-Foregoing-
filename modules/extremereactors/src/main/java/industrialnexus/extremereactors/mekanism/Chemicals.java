package industrialnexus.extremereactors.mekanism;

import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.machine.Tank;
import mekanism.api.Action;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.recipes.RotaryRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.BooleanSupplier;

/**
 * The vapor tank of a reactor, seen as a tank of the chemical that Mekanism's Rotary Condensentrator makes of the vapor. Only
 * loaded when Mekanism is installed.
 */
record Chemicals(MekanismPortEntity port) implements IChemicalHandler {
    static final BlockCapability<IChemicalHandler, @Nullable Direction> CAPABILITY =
            BlockCapability.createSided(ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler"), IChemicalHandler.class);

    static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(CAPABILITY, Content.entityType(PartType.MEKANISM_PORT), (part, side) ->
                Mekanism.works() && part.machine() != null && (side == null || side == part.facing()) ? new Chemicals((MekanismPortEntity) part) : null);
    }

    static BooleanSupplier outside(ServerLevel level, BlockPos pos, Direction side) {
        var cache = BlockCapabilityCache.create(CAPABILITY, level, pos, side);
        return () -> cache.getCapability() != null;
    }

    /** So much fluid makes so much of the chemical; smaller amounts cannot be converted. */
    private record Conversion(int fluid, ChemicalStack chemical) {
        long amount() {
            return chemical.getAmount();
        }
    }

    private static final Map<Fluid, Optional<Conversion>> KNOWN = new HashMap<>();
    /** The recipes that {@link #KNOWN} is about, of which there is a new manager after each reload. */
    private static WeakReference<RecipeManager> knownFrom = new WeakReference<>(null);

    private @Nullable Conversion conversion(@Nullable Tank tank) {
        if (tank == null || tank.amount() <= 0 || !Mekanism.works()) {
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
                    int needed = (int) recipe.getFluidInput().getNeededAmount(stack);
                    if (needed > 0) {
                        ChemicalStack made = recipe.getChemicalOutput(stack.copyWithAmount(needed));
                        if (!made.isEmpty()) {
                            return Optional.of(new Conversion(needed, made.copy()));
                        }
                    }
                }
            }
        } catch (LinkageError e) {
            Mekanism.failed(e);
        }
        return Optional.empty();
    }

    @Override
    public int getChemicalTanks() {
        return 1;
    }

    @Override
    public ChemicalStack getChemicalInTank(int index) {
        Tank tank = port.vapor();
        Conversion conversion = conversion(tank);
        return conversion == null || tank.amount() < conversion.fluid ? ChemicalStack.EMPTY : conversion.chemical.copyWithAmount(tank.amount() / conversion.fluid * conversion.amount());
    }

    @Override
    public void setChemicalInTank(int index, ChemicalStack stack) {
        // Only the reactor fills it.
    }

    @Override
    public long getChemicalTankCapacity(int index) {
        Tank tank = port.vapor();
        if (tank == null) {
            return 0;
        }
        Conversion conversion = conversion(tank);
        return conversion == null ? tank.capacity() : tank.capacity() / conversion.fluid * conversion.amount();
    }

    @Override
    public boolean isValid(int index, ChemicalStack stack) {
        return false;
    }

    @Override
    public ChemicalStack insertChemical(int index, ChemicalStack stack, Action action) {
        return stack;
    }

    @Override
    public ChemicalStack extractChemical(int index, long amount, Action action) {
        Tank tank = port.vapor();
        Conversion conversion = conversion(tank);
        if (conversion == null) {
            return ChemicalStack.EMPTY;
        }
        long times = Math.min(amount / conversion.amount(), tank.amount() / conversion.fluid);
        if (times <= 0) {
            return ChemicalStack.EMPTY;
        }
        if (action.execute()) {
            tank.drain((int) times * conversion.fluid, IFluidHandler.FluidAction.EXECUTE);
        }
        return conversion.chemical.copyWithAmount(times * conversion.amount());
    }
}
