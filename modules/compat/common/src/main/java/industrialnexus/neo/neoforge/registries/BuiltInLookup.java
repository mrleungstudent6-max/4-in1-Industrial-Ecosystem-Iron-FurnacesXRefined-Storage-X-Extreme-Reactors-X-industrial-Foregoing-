package industrialnexus.neo.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** Finds a registry by its key. */
final class BuiltInLookup {
    private BuiltInLookup() {}

    static @Nullable Registry<?> find(ResourceKey<? extends Registry<?>> key) {
        return BuiltInRegistries.REGISTRY.getValue(key.identifier());
    }
}
