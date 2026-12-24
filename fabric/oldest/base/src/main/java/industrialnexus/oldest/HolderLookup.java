package industrialnexus.oldest;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/** Newer versions look things up through this. */
public interface HolderLookup<T> {
    Optional<Holder<T>> get(ResourceKey<T> key);

    static <T> HolderLookup<T> forRegistry(Registry<T> registry) { return registry::getHolder; }
}
