package industrialnexus.neo.ext;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Tells which classes override a method that this layer adds to the game, so that all others keep the way of vanilla. */
public final class Overrides {
    private final String method;
    private final Class<?> owner;
    private final Class<?>[] parameters;
    private final Map<Class<?>, Boolean> known = new ConcurrentHashMap<>();

    public Overrides(Class<?> owner, String method, Class<?>... parameters) {
        this.owner = owner;
        this.method = method;
        this.parameters = parameters;
    }

    public boolean in(Object object) {
        return known.computeIfAbsent(object.getClass(), type -> {
            try {
                return type.getMethod(method, parameters).getDeclaringClass() != owner;
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException(method, e);
            }
        });
    }
}
