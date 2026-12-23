package industrialnexus.back.of;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

public final class ItemTags_ {
    /** The files of this port have it, as the game does not. */
    public static final TagKey SKULLS = TagKey.create(Registries.ITEM, new ResourceLocation("skulls"));

    private ItemTags_() {}
}
