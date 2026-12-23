package industrialnexus.extremereactors.computer;


import industrialnexus.extremereactors.Nbt;
import net.neoforged.neoforge.fluids.FluidStack;
import industrialnexus.extremereactors.machine.Turbine;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;

final class TurbineMethods {
    static final MachinePeripheral.Methods<Turbine> ALL = new MachinePeripheral.Methods<>(Turbine.class, TurbineMethods::add);

    private TurbineMethods() {
    }

    private static void add(MachinePeripheral.Methods<Turbine> all) {
        all.get("getVariant", m -> m.tier().name().toLowerCase(java.util.Locale.ROOT));
        all.get("getEnergyProducedLastTick", Turbine::generated);
        all.shown("getFluidAmountMax", t -> t.getCompound("vapor").getInt("capacity"));
        all.shown("getFluidFlowRate", t -> t.getInt("vapor_used"));
        all.get("getFluidFlowRateMax", Turbine::flow);
        all.get("getFluidFlowRateMaxMax", m -> m.tier().maxFlow);
        all.shown("getInputAmount", t -> t.getCompound("vapor").getInt("amount"));
        all.shown("getInputType", t -> name(t, "vapor"));
        all.shown("getOutputAmount", t -> t.getCompound("coolant").getInt("amount"));
        all.shown("getOutputType", t -> name(t, "coolant"));
        all.get("getRotorSpeed", Turbine::rpm);
        all.shown("getNumberOfBlades", t -> t.getInt("blades"));
        all.shown("getBladeEfficiency", t -> t.getFloat("efficiency") * 100);
        all.get("getRotorMass", Turbine::mass);
        all.get("getInductorEngaged", Turbine::engaged);
        all.get("getEnergyStats", m -> Map.of("energyStored", (double) m.energy().amount(), "energyCapacity", (double) m.energy().capacity(),
                "energyProducedLastTick", m.generated(), "energySystem", "FE"));

        all.set("setFluidFlowRateMax", (m, arguments) -> m.setFlow(arguments.getInt(0)));
        all.set("setVentNone", (m, arguments) -> m.setVent(Turbine.Vent.CLOSED));
        all.set("setVentOverflow", (m, arguments) -> m.setVent(Turbine.Vent.OVERFLOW));
        all.set("setVentAll", (m, arguments) -> m.setVent(Turbine.Vent.ALL));
        all.set("setInductorEngaged", (m, arguments) -> m.setEngaged(arguments.getBoolean(0)));
    }

    /** The original gives the name of the fluid here, not its id. */
    private static String name(CompoundTag shown, String tank) {
        return Nbt.string(shown.getCompound(tank), "fluid").map(id -> new FluidStack(BuiltInRegistries.FLUID.get(ResourceLocation.parse(id)), 1).getHoverName().getString()).orElse("");
    }
}
