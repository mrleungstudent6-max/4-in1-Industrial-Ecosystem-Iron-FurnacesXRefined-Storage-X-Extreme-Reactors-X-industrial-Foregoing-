package industrialnexus.oldest.of;

import net.minecraft.resources.ResourceLocation;

public final class ResourceLocation_ {
    private ResourceLocation_() {}

    public static String toShortLanguageKey(ResourceLocation id) { return id.getNamespace().equals("minecraft") ? id.getPath() : id.getNamespace() + "." + id.getPath(); }
}
