package industrialnexus.extremereactors.computer;

import industrialnexus.extremereactors.machine.Energizer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.ToLongFunction;

final class EnergizerMethods {
    private static final Map<String, ToLongFunction<Energizer>> VALUES = Map.of(
            "energyStored", m -> m.energy().amount(),
            "energyCapacity", m -> m.energy().capacity(),
            "energyIoLastTick", m -> m.lastIn() - m.lastOut(),
            "energyInsertedLastTick", Energizer::lastIn,
            "energyExtractedLastTick", Energizer::lastOut);

    static final MachinePeripheral.Methods<Energizer> ALL = new MachinePeripheral.Methods<>(Energizer.class, EnergizerMethods::add);

    private EnergizerMethods() {
    }

    private static void add(MachinePeripheral.Methods<Energizer> all) {
        VALUES.forEach((key, value) -> {
            String name = "getE" + key.substring(1);
            all.get(name, m -> (double) value.applyAsLong(m));
            all.get(name + "AsText", m -> MachinePeripheral.text(value.applyAsLong(m)));
        });
        all.get("getEnergyStats", m -> {
            Map<String, Object> stats = new HashMap<>(Map.of("energySystem", "FE"));
            VALUES.forEach((key, value) -> stats.put(key, (double) value.applyAsLong(m)));
            return stats;
        });
        all.get("getEnergyStatsAsText", m -> {
            Map<String, Object> stats = new HashMap<>(Map.of("energySystem", "FE"));
            VALUES.forEach((key, value) -> stats.put(key, MachinePeripheral.text(value.applyAsLong(m))));
            return stats;
        });
    }
}
