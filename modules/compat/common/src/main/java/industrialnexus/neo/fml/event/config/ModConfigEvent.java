package industrialnexus.neo.fml.event.config;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.fml.event.IModBusEvent;

public abstract class ModConfigEvent extends Event implements IModBusEvent {
    private final ModConfig config;

    ModConfigEvent(ModConfig config) { this.config = config; }

    public ModConfig getConfig() { return config; }

    public static class Loading extends ModConfigEvent {
        public Loading(ModConfig config) { super(config); }
    }

    public static class Reloading extends ModConfigEvent {
        public Reloading(ModConfig config) { super(config); }
    }

    public static class Unloading extends ModConfigEvent {
        public Unloading(ModConfig config) { super(config); }
    }
}
