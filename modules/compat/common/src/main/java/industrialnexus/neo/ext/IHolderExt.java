package industrialnexus.neo.ext;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;

/** Methods that NeoForge adds to holders. */
public interface IHolderExt<T> {
    @SuppressWarnings("unchecked")
    private Holder<T> self() { return (Holder<T>) this; }

    default Holder<T> getDelegate() { return self(); }

    default @org.jspecify.annotations.Nullable ResourceKey<T> getKey() { return self().unwrapKey().orElse(null); }

    default ResourceKey<T> key() { return self().unwrapKey().orElseThrow(); }
}
