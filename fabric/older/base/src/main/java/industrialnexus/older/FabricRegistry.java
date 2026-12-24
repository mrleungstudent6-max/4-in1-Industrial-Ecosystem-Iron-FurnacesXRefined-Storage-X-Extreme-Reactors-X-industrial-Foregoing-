package industrialnexus.older;

import net.minecraft.resources.ResourceLocation;

/** Every registry, by a mixin. Old names are looked up in the registry itself in newer versions of Fabric. */
public interface FabricRegistry {
    void addAlias(ResourceLocation old, ResourceLocation now);
}
