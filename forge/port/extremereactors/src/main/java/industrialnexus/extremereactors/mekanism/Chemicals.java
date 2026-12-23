package industrialnexus.extremereactors.mekanism;

import industrialnexus.extremereactors.machine.Tank;
import industrialnexus.neo.neoforge.fluids.capability.IFluidHandler;
import mekanism.api.Action;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.chemical.gas.IGasHandler;
import mekanism.api.recipes.RotaryRecipe;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The vapor tank of a reactor, seen as a tank of the gas that Mekanism's Rotary Condensentrator makes of the vapor. Only
 * loaded when Mekanism is installed.
 */
record Chemicals(MekanismPortEntity port) implements IGasHandler {
    private static final Capability<IGasHandler> CAPABILITY = CapabilityManager.get(new CapabilityToken<>() { });

    /** So much fluid makes so much of the gas; smaller amounts cannot be converted. */
    private record Conversion(int fluid, GasStack gas) {
        long amount() {
            return gas.getAmount();
        }
    }

    private static final Map<Fluid, Optional<Conversion>> KNOWN = new HashMap<>();
    /** The recipes that {@link #KNOWN} is about, which are others after each reload. */
    private static WeakReference<Object> knownFrom = new WeakReference<>(null);

    static void init() {
        MinecraftForge.EVENT_BUS.addGenericListener(BlockEntity.class, (AttachCapabilitiesEvent<BlockEntity> event) -> {
            if (event.getObject() instanceof MekanismPortEntity port) {
                LazyOptional<IGasHandler> handler = LazyOptional.of(() -> new Chemicals(port));
                event.addCapability(new ResourceLocation("bigreactors", "vapor"), new ICapabilityProvider() {
                    @Override
                    public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
                        return Mekanism.works() && capability == CAPABILITY && port.machine() != null && (side == null || side == port.facing()) ? handler.cast() : LazyOptional.empty();
                    }
                });
                event.addListener(handler::invalidate);
            }
        });
    }

    static boolean isAt(@Nullable BlockEntity entity, Direction side) {
        return entity != null && entity.getCapability(CAPABILITY, side).isPresent();
    }

    private @Nullable Conversion conversion(@Nullable Tank tank) {
        if (tank == null || tank.amount() <= 0 || !Mekanism.works()) {
            return null;
        }
        RecipeManager recipes = port.world().getServer().getRecipeManager();
        // The manager stays the same one here, but the recipes in it do not.
        Object now = recipes.getRecipes().stream().findFirst().map(r -> (Object) r).orElse(recipes);
        if (knownFrom.get() != now) {
            KNOWN.clear();
            knownFrom = new WeakReference<>(now);
        }
        return KNOWN.computeIfAbsent(tank.fluid(), fluid -> find(recipes, fluid)).orElse(null);
    }

    private static Optional<Conversion> find(RecipeManager recipes, Fluid fluid) {
        try {
            FluidStack stack = new FluidStack(fluid, Integer.MAX_VALUE);
            for (Recipe<?> any : recipes.getRecipes()) {
                if ((Object) any instanceof RotaryRecipe recipe && recipe.hasFluidToGas()) {
                    int needed = (int) recipe.getFluidInput().getNeededAmount(stack);
                    if (needed > 0) {
                        GasStack made = recipe.getGasOutput(new FluidStack(fluid, needed));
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
    public int getTanks() {
        return 1;
    }

    @Override
    public GasStack getChemicalInTank(int index) {
        Tank tank = port.vapor();
        Conversion conversion = conversion(tank);
        return conversion == null || tank.amount() < conversion.fluid ? GasStack.EMPTY : new GasStack(conversion.gas, tank.amount() / conversion.fluid * conversion.amount());
    }

    @Override
    public void setChemicalInTank(int index, GasStack stack) {
        // Only the reactor fills it.
    }

    @Override
    public long getTankCapacity(int index) {
        Tank tank = port.vapor();
        if (tank == null) {
            return 0;
        }
        Conversion conversion = conversion(tank);
        return conversion == null ? tank.capacity() : tank.capacity() / conversion.fluid * conversion.amount();
    }

    @Override
    public boolean isValid(int index, GasStack stack) {
        return false;
    }

    @Override
    public GasStack insertChemical(int index, GasStack stack, Action action) {
        return stack;
    }

    @Override
    public GasStack extractChemical(int index, long amount, Action action) {
        Tank tank = port.vapor();
        Conversion conversion = conversion(tank);
        if (conversion == null) {
            return GasStack.EMPTY;
        }
        long times = Math.min(amount / conversion.amount(), tank.amount() / conversion.fluid);
        if (times <= 0) {
            return GasStack.EMPTY;
        }
        if (action.execute()) {
            tank.drain((int) times * conversion.fluid, IFluidHandler.FluidAction.EXECUTE);
        }
        return new GasStack(conversion.gas, times * conversion.amount());
    }
}
