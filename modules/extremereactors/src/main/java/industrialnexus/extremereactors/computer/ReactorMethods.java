package industrialnexus.extremereactors.computer;

import industrialnexus.storage.Nbt;
import dan200.computercraft.api.lua.IArguments;
import dan200.computercraft.api.lua.LuaException;
import industrialnexus.extremereactors.entity.ControlRodEntity;
import industrialnexus.extremereactors.machine.Reactor;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Control rods are counted from 0, as in the original. */
final class ReactorMethods {
    static final MachinePeripheral.Methods<Reactor> ALL = new MachinePeripheral.Methods<>(Reactor.class, ReactorMethods::add);

    private ReactorMethods() {
    }

    private static void add(MachinePeripheral.Methods<Reactor> all) {
        all.get("getVariant", m -> m.tier().name().toLowerCase(java.util.Locale.ROOT));

        all.get("getFuelTemperature", Reactor::fuelHeat);
        all.get("getCasingTemperature", Reactor::reactorHeat);
        all.get("getFuelAmount", Reactor::fuel);
        all.get("getWasteAmount", Reactor::waste);
        all.shown("getFuelAmountMax", t -> Nbt.getIntOr(t, "fuel_capacity", 0));
        all.shown("getFuelReactivity", t -> Nbt.getFloatOr(t, "fertility", 1) * 100);
        all.shown("getFuelConsumedLastTick", t -> Nbt.getFloatOr(t, "fuel_used", 0));
        all.shown("isActivelyCooled", ReactorMethods::cooled);
        all.shown("getEnergyProducedLastTick", t -> cooled(t) ? 0.0 : Nbt.getDoubleOr(t, "generated", 0));
        all.shown("getHotFluidProducedLastTick", t -> cooled(t) ? Nbt.getDoubleOr(t, "generated", 0) : 0.0);
        fluid(all, "Coolant", "coolant");
        fluid(all, "HotFluid", "vapor");

        all.get("getNumberOfControlRods", m -> m.controlRods().size());
        all.find("getControlRodName", (m, arguments) -> {
            ControlRodEntity rod = rod(m, arguments);
            return rod == null ? null : rod.name();
        });
        all.find("getControlRodLevel", (m, arguments) -> {
            ControlRodEntity rod = rod(m, arguments);
            return rod == null ? null : rod.insertion();
        });
        all.find("getControlRodLocation", (m, arguments) -> {
            ControlRodEntity rod = rod(m, arguments);
            if (rod == null) {
                return null;
            }
            BlockPos at = rod.getBlockPos().subtract(m.min());
            return Map.of("x", at.getX(), "y", at.getY(), "z", at.getZ());
        });
        all.get("getControlRodsLevels", m -> {
            Map<Integer, Integer> levels = new HashMap<>();
            for (ControlRodEntity rod : m.controlRods()) {
                levels.put(levels.size(), rod.insertion());
            }
            return levels;
        });

        all.get("getEnergyStats", m -> {
            CompoundTag shown = MachinePeripheral.shownBy(m);
            return Map.of("energyStored", (double) m.energy().amount(), "energyCapacity", (double) m.energy().capacity(),
                    "energyProducedLastTick", Nbt.getDoubleOr(shown, "generated", 0), "energySystem", "FE");
        });
        all.shown("getFuelStats", t -> Map.of("fuelAmount", Nbt.getIntOr(t, "fuel", 0), "fuelCapacity", Nbt.getIntOr(t, "fuel_capacity", 0),
                "fuelTemperature", Nbt.getDoubleOr(t, "fuel_heat", 0), "fuelConsumedLastTick", Nbt.getFloatOr(t, "fuel_used", 0),
                "fuelReactivity", Nbt.getFloatOr(t, "fertility", 1) * 100, "wasteAmount", Nbt.getIntOr(t, "waste", 0)));
        all.shown("getHotFluidStats", t -> {
            Map<String, Object> stats = tank(t, "vapor");
            stats.put("fluidProducedLastTick", cooled(t) ? Nbt.getDoubleOr(t, "generated", 0) : 0.0);
            return stats;
        });
        all.shown("getCoolantFluidStats", t -> tank(t, "coolant"));

        all.set("setControlRodLevel", (m, arguments) -> {
            int level = level(arguments.getInt(1));
            ControlRodEntity rod = rod(m, arguments);
            if (rod != null) {
                rod.setInsertion(level);
            }
        });
        all.set("setAllControlRodLevels", (m, arguments) -> m.setInsertion(level(arguments.getInt(0))));
        all.set("setControlRodsLevels", (m, arguments) -> {
            Map<?, ?> table = arguments.getTable(0);
            List<ControlRodEntity> rods = m.controlRods();
            if (table.size() != rods.size()) {
                throw new LuaException("Expected " + rods.size() + " levels, got " + table.size());
            }
            int[] levels = new int[rods.size()];
            for (int i = 0; i < levels.length; i++) {
                if (!(table.get((double) i) instanceof Number number)) {
                    throw new LuaException("No level for control rod " + i);
                }
                levels[i] = level((int) Math.round(number.doubleValue()));
            }
            for (int i = 0; i < levels.length; i++) {
                rods.get(i).setInsertion(levels[i]);
            }
        });
        all.set("setControlRodName", (m, arguments) -> {
            String name = arguments.getString(1);
            ControlRodEntity rod = rod(m, arguments);
            if (rod != null) {
                rod.setName(name);
            }
        });
        all.set("doEjectWaste", (m, arguments) -> m.eject(false, null, false));
        all.set("doEjectFuel", (m, arguments) -> m.eject(true, null, false));
    }

    private static boolean cooled(CompoundTag shown) {
        return Nbt.getBooleanOr(shown, "cooled", false);
    }

    private static int level(int percent) throws LuaException {
        if (percent < 0 || percent > 100) {
            throw new LuaException("Expected a level from 0 to 100, got " + percent);
        }
        return percent;
    }

    private static @Nullable ControlRodEntity rod(Reactor reactor, IArguments arguments) throws LuaException {
        int index = arguments.getInt(0);
        List<ControlRodEntity> rods = reactor.controlRods();
        return index < 0 || index >= rods.size() ? null : rods.get(index);
    }

    private static void fluid(MachinePeripheral.Methods<Reactor> all, String name, String key) {
        all.shown("get" + name + "Amount", t -> Nbt.getIntOr(Nbt.getCompoundOrEmpty(t, key), "amount", 0));
        all.shown("get" + name + "AmountMax", t -> Nbt.getIntOr(Nbt.getCompoundOrEmpty(t, key), "capacity", 0));
        all.shown("get" + name + "Type", t -> industrialnexus.storage.Nbt.getString(Nbt.getCompoundOrEmpty(t, key), "fluid").orElse(null));
    }

    private static Map<String, Object> tank(CompoundTag shown, String key) {
        CompoundTag tank = Nbt.getCompoundOrEmpty(shown, key);
        Map<String, Object> stats = new HashMap<>();
        industrialnexus.storage.Nbt.getString(tank, "fluid").ifPresent(fluid -> stats.put("fluidType", fluid));
        stats.put("fluidAmount", Nbt.getIntOr(tank, "amount", 0));
        stats.put("fluidCapacity", Nbt.getIntOr(tank, "capacity", 0));
        return stats;
    }
}
