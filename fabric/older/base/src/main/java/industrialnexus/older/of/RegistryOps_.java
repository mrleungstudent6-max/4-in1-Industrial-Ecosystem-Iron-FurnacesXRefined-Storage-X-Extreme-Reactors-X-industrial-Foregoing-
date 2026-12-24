package industrialnexus.older.of;

import industrialnexus.older.HolderGetter;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

public final class RegistryOps_ {
    private RegistryOps_() {}

    @SuppressWarnings("unchecked")
    public static Optional getter(RegistryOps ops, ResourceKey key) {
        Optional<? extends Registry> registry = ops.registry(key);
        return registry.map(r -> (HolderGetter) k -> r.getHolder(k));
    }
}
