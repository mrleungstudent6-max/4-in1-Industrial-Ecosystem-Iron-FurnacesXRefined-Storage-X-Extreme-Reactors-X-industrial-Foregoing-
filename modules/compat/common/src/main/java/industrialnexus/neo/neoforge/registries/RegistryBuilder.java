package industrialnexus.neo.neoforge.registries;

import com.mojang.serialization.Lifecycle;
import industrialnexus.neo.platform.Services;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public class RegistryBuilder<T> {
    private final ResourceKey<? extends Registry<T>> key;
    private boolean sync;

    public RegistryBuilder(ResourceKey<? extends Registry<T>> key) { this.key = key; }

    public RegistryBuilder<T> sync(boolean sync) {
        this.sync = sync;
        return this;
    }

    public Registry<T> create() {
        Registry<T> registry = new MappedRegistry<>(key, Lifecycle.stable(), false);
        Services.PLATFORM.registerRegistry(registry, sync);
        return registry;
    }
}
