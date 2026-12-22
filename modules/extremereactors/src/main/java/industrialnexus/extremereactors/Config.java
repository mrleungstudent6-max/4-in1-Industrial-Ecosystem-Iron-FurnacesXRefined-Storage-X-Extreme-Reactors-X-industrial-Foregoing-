package industrialnexus.extremereactors;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();

    public static final ModConfigSpec.DoubleValue FUEL_USAGE = multiplier("fuelUsageMultiplier", "How much fuel reactors use.");
    public static final ModConfigSpec.DoubleValue POWER = multiplier("powerProductionMultiplier", "Energy made by reactors and turbines.");
    public static final ModConfigSpec.DoubleValue REACTOR_POWER = multiplier("reactorPowerProductionMultiplier", "Energy made by reactors, on top of powerProductionMultiplier.");
    public static final ModConfigSpec.DoubleValue TURBINE_POWER = multiplier("turbinePowerProductionMultiplier", "Energy made by turbines, on top of powerProductionMultiplier.");
    public static final ModConfigSpec.DoubleValue TURBINE_FLUID = multiplier("turbineFluidPerBladeMultiplier", "Vapor each turbine blade can use.");
    public static final ModConfigSpec.DoubleValue TURBINE_AERO_DRAG = multiplier("turbineAeroDragMultiplier", "Drag of the turbine blades.");
    public static final ModConfigSpec.DoubleValue TURBINE_COIL_DRAG = multiplier("turbineCoilDragMultiplier", "Drag of the turbine coils.");
    public static final ModConfigSpec.DoubleValue TURBINE_MASS_DRAG = multiplier("turbineMassDragMultiplier", "Drag caused by the mass of the rotor.");
    public static final ModConfigSpec.IntValue REACTOR_SIZE = size("maxReactorSize", 32);
    public static final ModConfigSpec.IntValue REACTOR_HEIGHT = size("maxReactorHeight", 48);
    public static final ModConfigSpec.IntValue TURBINE_SIZE = size("maxTurbineSize", 32);
    public static final ModConfigSpec.IntValue TURBINE_HEIGHT = size("maxTurbineHeight", 32);
    public static final ModConfigSpec.IntValue FLUIDIZER_SIZE = size("maxFluidizerSize", 16);
    public static final ModConfigSpec.IntValue FLUIDIZER_HEIGHT = size("maxFluidizerHeight", 16);
    public static final ModConfigSpec.IntValue ENERGIZER_SIZE = size("maxEnergizerSize", 32);
    public static final ModConfigSpec.IntValue ENERGIZER_HEIGHT = size("maxEnergizerHeight", 32);
    public static final ModConfigSpec.IntValue FLUIDIZER_ENERGY = B.comment("FE per tick for each started bucket of result.")
            .defineInRange("fluidizerEnergyPerTick", 25, 0, 1_000_000);
    public static final ModConfigSpec.IntValue REDSTONE_TICKS = B.comment("Ticks between two updates of redstone ports that give a signal.")
            .defineInRange("ticksPerRedstoneUpdate", 20, 1, 1200);

    public static final ModConfigSpec SPEC = B.build();

    private Config() {
    }

    private static ModConfigSpec.DoubleValue multiplier(String name, String comment) {
        return B.comment(comment).defineInRange(name, 1.0, 0.0, 100.0);
    }

    private static ModConfigSpec.IntValue size(String name, int max) {
        return B.comment("Largest side in blocks, counting the casing.").defineInRange(name, max, 3, max == 48 ? 48 : 32);
    }
}
