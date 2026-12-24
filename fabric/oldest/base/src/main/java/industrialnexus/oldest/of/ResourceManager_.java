package industrialnexus.oldest.of;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public final class ResourceManager_ {
    private ResourceManager_() {}

    public static Optional<Resource> getResource(ResourceManager resources, ResourceLocation id) {
        try { return resources.hasResource(id) ? Optional.of(resources.getResource(id)) : Optional.empty(); } catch (IOException e) { return Optional.empty(); }
    }

    /** Only the names are asked for, so nothing is opened. */
    public static Map listResources(ResourceManager resources, String folder, Predicate wanted) {
        Map<ResourceLocation, Resource> found = new LinkedHashMap<>();
        for (ResourceLocation id : resources.listResources(folder, name -> true)) if (wanted.test(id)) found.put(id, null);
        return found;
    }
}
