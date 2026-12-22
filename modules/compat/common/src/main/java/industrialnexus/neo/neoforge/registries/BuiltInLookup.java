package industrialnexus.neo.neoforge.registries;

import industrialnexus.neo.platform.Services;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** Finds a registry by its key, those of the client included. */
final class BuiltInLookup {
    private BuiltInLookup() {}

    static @Nullable Registry<?> find(ResourceKey<? extends Registry<?>> key) {
        Registry<?> registry = BuiltInRegistries.REGISTRY.getValue(key.identifier());
        return registry == null && Services.PLATFORM.isClient() ? Client.find(key) : registry;
    }

    private static final class Client {
        static @Nullable Registry<?> find(ResourceKey<? extends Registry<?>> key) { return net.minecraft.client.core.registries.BuiltInClientRegistries.REGISTRY.getValue(key.identifier()); }
    }
}
