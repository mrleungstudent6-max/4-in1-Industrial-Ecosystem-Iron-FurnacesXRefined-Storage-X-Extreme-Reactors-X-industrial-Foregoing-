package industrialnexus.older.of;

import net.minecraft.resources.ResourceLocation;

public final class ResourceLocation_ {
    private ResourceLocation_() {}

    public static ResourceLocation withPath(ResourceLocation id, String path) { return new ResourceLocation(id.getNamespace(), path); }
}
