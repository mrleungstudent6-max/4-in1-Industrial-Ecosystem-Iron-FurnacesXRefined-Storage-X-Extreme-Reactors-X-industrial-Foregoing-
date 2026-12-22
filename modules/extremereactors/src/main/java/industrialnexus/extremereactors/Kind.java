package industrialnexus.extremereactors;

import industrialnexus.extremereactors.machine.Energizer;
import industrialnexus.extremereactors.machine.Fluidizer;
import industrialnexus.extremereactors.machine.Machine;
import industrialnexus.extremereactors.machine.Reactor;
import industrialnexus.extremereactors.machine.Reprocessor;
import industrialnexus.extremereactors.machine.Turbine;

import java.util.Locale;
import java.util.function.Supplier;

public enum Kind {
    REACTOR(Reactor::new),
    TURBINE(Turbine::new),
    REPROCESSOR(Reprocessor::new),
    FLUIDIZER(Fluidizer::new),
    ENERGIZER(Energizer::new);

    public final String id = name().toLowerCase(Locale.ROOT);
    public final Supplier<Machine> factory;

    Kind(Supplier<Machine> factory) {
        this.factory = factory;
    }

    public boolean tiered() {
        return this == REACTOR || this == TURBINE;
    }
}
