package industrialnexus.back.of;

import com.mojang.serialization.DynamicOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;

public final class HolderLookup$Provider_ {
    private HolderLookup$Provider_() {}

    public static RegistryOps createSerializationContext(HolderLookup.Provider registries, DynamicOps ops) { return RegistryOps.create(ops, registries); }
}
