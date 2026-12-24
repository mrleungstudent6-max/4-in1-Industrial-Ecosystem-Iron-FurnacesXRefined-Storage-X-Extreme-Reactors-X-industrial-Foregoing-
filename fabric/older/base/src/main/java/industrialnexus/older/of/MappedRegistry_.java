package industrialnexus.older.of;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.Holder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;

public final class MappedRegistry_ {
    private MappedRegistry_() {}

    @SuppressWarnings("unchecked")
    public static MappedRegistry make(ResourceKey key, Lifecycle lifecycle, boolean intrusive) { return new MappedRegistry(key, lifecycle, null); }

    @SuppressWarnings("unchecked")
    public static Holder.Reference register(MappedRegistry registry, ResourceKey key, Object value, Lifecycle lifecycle) { return (Holder.Reference) registry.register(key, value, lifecycle); }
}
