package industrialnexus.older.of;

import com.mojang.serialization.Lifecycle;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceKey;

public final class FabricRegistryBuilder_ {
    private FabricRegistryBuilder_() {}

    @SuppressWarnings("unchecked")
    public static FabricRegistryBuilder createSimple(ResourceKey key) { return FabricRegistryBuilder.from(new MappedRegistry(key, Lifecycle.stable(), null)); }
}
