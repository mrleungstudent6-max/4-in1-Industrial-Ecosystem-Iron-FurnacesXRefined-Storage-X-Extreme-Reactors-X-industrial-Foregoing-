package industrialnexus.older;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;

public interface HolderGetter<T> {
    Optional<Holder<T>> get(ResourceKey<T> key);
}
