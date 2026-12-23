package industrialnexus.neo.ext;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.jetbrains.annotations.Nullable;

/** Tells which classes override a method that this layer adds to the game, so that all others keep the way of vanilla. */
public final class Overrides {
    private final String method;
    private final Class<?> owner;
    /** Null if this mod loader has the method itself, so that this layer does not add it. */
    private final @Nullable MethodType signature;
    private final Map<Class<?>, Boolean> known = new ConcurrentHashMap<>();

    public Overrides(Class<?> owner, String method, Class<?>... parameters) {
        this.owner = owner;
        this.method = method;
        // The method is one of an interface of this layer, whose methods can be listed anywhere.
        this.signature = Arrays.stream(owner.getMethods()).filter(m -> m.getName().equals(method) && Arrays.equals(m.getParameterTypes(), parameters)).findFirst()
                .map(m -> MethodType.methodType(m.getReturnType(), parameters)).orElse(null);
    }

    /**
     * A mod loader may give blocks and items methods with client classes in them. Class.getMethod looks at all methods of all parents and fails on a
     * server then; this only looks at the class that has the method in the end.
     */
    public boolean in(Object object) {
        return signature != null && known.computeIfAbsent(object.getClass(), type -> {
            try {
                MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(type, MethodHandles.lookup());
                // The handle itself names the class that was asked, not the one that has the method.
                return lookup.revealDirect(lookup.findVirtual(type, method, signature)).reflectAs(Method.class, lookup).getDeclaringClass() != owner;
            } catch (NoClassDefFoundError e) {
                return true; // The methods of the owner can be listed, so it is another class.
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(method, e);
            }
        });
    }
}
