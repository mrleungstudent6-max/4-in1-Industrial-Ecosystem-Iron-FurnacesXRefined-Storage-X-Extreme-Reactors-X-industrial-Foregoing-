package industrialnexus.older.of;

import industrialnexus.older.HolderLookup$RegistryLookup;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;

public final class HolderLookup$Provider_ {
    private HolderLookup$Provider_() {}

    @SuppressWarnings("unchecked")
    public static HolderLookup$RegistryLookup lookupOrThrow(RegistryAccess registries, ResourceKey key) { return new HolderLookup$RegistryLookup(registries.registryOrThrow(key)); }
}
