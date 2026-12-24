package industrialnexus.older.of;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

public final class Registry_ {
    private Registry_() {}

    @SuppressWarnings("unchecked")
    public static Holder wrapAsHolder(Registry registry, Object value) {
        Optional<ResourceKey> key = registry.getResourceKey(value);
        Optional<Holder> holder = key.isPresent() ? registry.getHolder(key.get()) : Optional.empty();
        return holder.orElseGet(() -> Holder.direct(value));
    }
}
