package industrialnexus.neo.bus.api;

import java.util.function.Consumer;

public interface IEventBus {
    /** Adds the methods with {@link SubscribeEvent}: static ones of a class, or those of an object. */
    void register(Object target);

    void unregister(Object target);

    <T extends Event> void addListener(Class<T> type, Consumer<T> consumer);

    <T extends Event> void addListener(EventPriority priority, Class<T> type, Consumer<T> consumer);

    <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> type, Consumer<T> consumer);

    <T extends Event> T post(T event);

    /** False lets the callers skip the work of making events that nobody wants. */
    boolean hasListeners(Class<? extends Event> type);
}
