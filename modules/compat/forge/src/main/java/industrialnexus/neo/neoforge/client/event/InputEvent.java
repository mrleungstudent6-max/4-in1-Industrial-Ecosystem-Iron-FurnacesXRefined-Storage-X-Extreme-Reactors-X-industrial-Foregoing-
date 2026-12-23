package industrialnexus.neo.neoforge.client.event;

import industrialnexus.neo.bus.api.Event;

/** The bundled mods only want to know that there was input. */
public abstract class InputEvent extends Event {
    public static class Key extends InputEvent {}

    public abstract static class MouseButton extends InputEvent {
        public static class Pre extends MouseButton {}
    }
}
