// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package industrialnexus.core.fabric;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

import net.fabricmc.loader.api.LanguageAdapter;
import net.fabricmc.loader.api.LanguageAdapterException;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.resources.ResourceLocation;

/** Makes the entrypoints of the modules. Those of a module that is off do nothing, and its classes are never loaded. */
public final class ModuleAdapter implements LanguageAdapter {
    @Override
    public <T> T create(ModContainer mod, String value, Class<T> type) throws LanguageAdapterException {
        String id = mod.getMetadata().getId();
        if (!Modules.isOff(id)) return LanguageAdapter.getDefault().create(mod, value, type);
        if (!type.isInterface()) throw new LanguageAdapterException(id + " is switched off");
        InvocationHandler nothing = (proxy, method, args) -> {
            if (method.isDefault()) return InvocationHandler.invokeDefault(proxy, method, args);
            if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
            if (method.getName().equals("equals")) return proxy == args[0];
            if (method.getName().equals("toString")) return id + " (switched off)";
            // JEI wants a name from each plugin.
            return method.getReturnType() == ResourceLocation.class ? ResourceLocation.fromNamespaceAndPath(id, "switched_off") : null;
        };
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, nothing));
    }
}
