package industrialnexus.older;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public record HolderLookup$RegistryLookup(Registry registry) {
    @SuppressWarnings("unchecked")
    public Holder.Reference getOrThrow(ResourceKey key) { return (Holder.Reference) registry.getHolderOrThrow(key); }
}
