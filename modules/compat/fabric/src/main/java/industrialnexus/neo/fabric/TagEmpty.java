package industrialnexus.neo.fabric;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagManager;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** Fabric only asks whether a tag exists, but an ingredient also needs something in it. */
public record TagEmpty(ResourceLocation tag) implements ResourceCondition {
    static final ResourceConditionType<TagEmpty> TYPE = ResourceConditionType.create(ResourceLocation.fromNamespaceAndPath("industrialnexus", "tag_empty"),
            ResourceLocation.CODEC.fieldOf("tag").xmap(TagEmpty::new, TagEmpty::tag));
    /** The tags that belong to the data files that are being read. The registries only get them afterwards. */
    public static volatile @Nullable TagManager current;

    @Override
    public ResourceConditionType<TagEmpty> getType() { return TYPE; }

    @Override
    public boolean test(HolderLookup.@Nullable Provider registries) {
        TagManager tags = current;
        if (tags != null) for (TagManager.LoadResult<?> result : tags.getResult()) if (result.key().equals(Registries.ITEM)) {
            var entries = result.tags().get(tag);
            return entries == null || entries.isEmpty();
        }
        return true;
    }
}
