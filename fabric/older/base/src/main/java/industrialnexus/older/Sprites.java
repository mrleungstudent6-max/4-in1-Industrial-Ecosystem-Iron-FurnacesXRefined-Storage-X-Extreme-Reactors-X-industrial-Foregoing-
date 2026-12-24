package industrialnexus.older;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** In newer versions every picture of a block or an item is in the atlas; here only those of models are. */
public final class Sprites {
    static final Set<String> OURS = Set.of("bigreactors", "industrialforegoing", "ironfurnaces", "refinedstorage", "titanium");

    private Sprites() {}

    public static Set<ResourceLocation> all(ResourceManager resources) {
        Set<ResourceLocation> all = new LinkedHashSet<>();
        for (String folder : List.of("block", "item", "fluid"))
            for (ResourceLocation file : resources.listResources("textures/" + folder, id -> OURS.contains(id.getNamespace()) && id.getPath().endsWith(".png")).keySet())
                all.add(new ResourceLocation(file.getNamespace(), file.getPath().substring("textures/".length(), file.getPath().length() - ".png".length())));
        return all;
    }
}
