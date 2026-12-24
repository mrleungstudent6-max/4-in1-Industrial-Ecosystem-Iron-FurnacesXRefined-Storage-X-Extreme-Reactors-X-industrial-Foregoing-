package industrialnexus.neo.bus;

import industrialnexus.neo.bus.api.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/** Written for Industrial Nexus. Listeners are called in order of priority, then in the order in which they were added. */
public final class SimpleEventBus implements IEventBus {
    private record Listener(Class<?> type, EventPriority priority, boolean receiveCanceled, Object owner, Consumer<Event> consumer) {}

    private final List<Listener> listeners = new ArrayList<>();
    private final Map<Class<?>, Listener[]> byEvent = new ConcurrentHashMap<>();

    private synchronized void add(Listener listener) {
        int i = listeners.size();
        while (i > 0 && listeners.get(i - 1).priority.compareTo(listener.priority) > 0) i--;
        listeners.add(i, listener);
        byEvent.clear();
    }

    private synchronized Listener[] find(Class<?> event) {
        return byEvent.computeIfAbsent(event, type -> listeners.stream().filter(l -> l.type.isAssignableFrom(type)).toArray(Listener[]::new));
    }

    @Override
    public void register(Object target) { register(target, event -> true); }

    /** Adds only the listeners for some kinds of event. */
    public void register(Object target, java.util.function.Predicate<Class<?>> wanted) {
        boolean isClass = target instanceof Class<?>;
        Class<?> type = isClass ? (Class<?>) target : target.getClass();
        for (Method method : type.getMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null || Modifier.isStatic(method.getModifiers()) != isClass || !wanted.test(method.getParameterTypes()[0])) continue;
            method.setAccessible(true);
            try {
                MethodHandle handle = MethodHandles.lookup().unreflect(method);
                if (!isClass) handle = handle.bindTo(target);
                MethodHandle call = handle.asType(MethodType.methodType(void.class, Event.class));
                add(new Listener(method.getParameterTypes()[0], annotation.priority(), annotation.receiveCanceled(), target, event -> {
                    try {
                        call.invokeExact(event);
                    } catch (RuntimeException | Error e) {
                        throw e;
                    } catch (Throwable e) {
                        throw new RuntimeException(e);
                    }
                }));
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot listen with " + method, e);
            }
        }
    }

    @Override
    public synchronized void unregister(Object target) {
        listeners.removeIf(l -> l.owner == target);
        byEvent.clear();
    }

    @Override
    public <T extends Event> void addListener(Class<T> type, Consumer<T> consumer) {
        addListener(EventPriority.NORMAL, false, type, consumer);
    }

    @Override
    public <T extends Event> void addListener(EventPriority priority, Class<T> type, Consumer<T> consumer) {
        addListener(priority, false, type, consumer);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends Event> void addListener(EventPriority priority, boolean receiveCanceled, Class<T> type, Consumer<T> consumer) {
        add(new Listener(type, priority, receiveCanceled, consumer, (Consumer<Event>) (Consumer<?>) consumer));
    }

    @Override
    public <T extends Event> T post(T event) {
        for (Listener listener : find(event.getClass())) {
            if (listener.receiveCanceled || !(event instanceof ICancellableEvent c) || !c.isCanceled()) listener.consumer.accept(event);
        }
        return event;
    }

    @Override
    public boolean hasListeners(Class<? extends Event> type) {
        return find(type).length > 0;
    }
}
