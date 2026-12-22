package industrialnexus.neo.ext;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;

public interface IHolderProviderExt {
    default <T> Holder<T> holderOrThrow(ResourceKey<T> key) { return ((HolderLookup.Provider) this).lookupOrThrow(key.registryKey()).getOrThrow(key); }
}
