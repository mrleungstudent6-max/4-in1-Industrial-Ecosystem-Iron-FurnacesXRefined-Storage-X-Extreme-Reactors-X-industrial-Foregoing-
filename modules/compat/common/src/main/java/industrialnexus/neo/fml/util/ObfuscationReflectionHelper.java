package industrialnexus.neo.fml.util;

import java.lang.reflect.Method;

public final class ObfuscationReflectionHelper {
    private ObfuscationReflectionHelper() {}

    public static Method findMethod(Class<?> type, String name, Class<?>... parameters) {
        try {
            Method method = type.getDeclaredMethod(name, parameters);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException e) {
            throw new IllegalStateException("Cannot find " + type.getName() + "." + name, e);
        }
    }
}
