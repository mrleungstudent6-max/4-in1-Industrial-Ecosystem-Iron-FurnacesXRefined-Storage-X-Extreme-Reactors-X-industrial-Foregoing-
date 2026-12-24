package industrialnexus.neo.bus.api;

/** Base class of everything that can be posted on an {@link IEventBus}. */
public abstract class Event {
    boolean canceled;
}
