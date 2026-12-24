package industrialnexus.oldest.of;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

/** The tag itself is among the data of this port. */
public final class BiomeTags_ {
    private BiomeTags_() {}

    public static final TagKey<Biome> IS_END = TagKey.create(Registry.BIOME_REGISTRY, new ResourceLocation("is_end"));
}
