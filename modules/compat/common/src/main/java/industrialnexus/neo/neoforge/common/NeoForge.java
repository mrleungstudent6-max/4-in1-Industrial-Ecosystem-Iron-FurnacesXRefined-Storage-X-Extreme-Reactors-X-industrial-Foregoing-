package industrialnexus.neo.neoforge.common;

import industrialnexus.neo.bus.SimpleEventBus;
import industrialnexus.neo.bus.api.IEventBus;

/** The game events. Only events that a bundled mod listens to are raised. */
public final class NeoForge {
    public static final IEventBus EVENT_BUS = new SimpleEventBus();

    private NeoForge() {}
}
