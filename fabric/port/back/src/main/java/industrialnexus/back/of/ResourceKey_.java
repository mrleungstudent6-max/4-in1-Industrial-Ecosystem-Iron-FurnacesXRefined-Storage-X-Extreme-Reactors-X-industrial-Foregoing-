package industrialnexus.back.of;

import net.minecraft.resources.ResourceKey;

public final class ResourceKey_ {
    private ResourceKey_() {}

    public static ResourceKey registryKey(ResourceKey key) { return ResourceKey.createRegistryKey(key.registry()); }
}
