package industrialnexus.neo.fabric;

import industrialnexus.back.ResourceCondition;
import industrialnexus.back.ResourceConditionType;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagManager;
import org.jetbrains.annotations.Nullable;

/** Fabric only asks whether a tag exists, but an ingredient also needs something in it. */
public record TagEmpty(ResourceLocation tag) implements ResourceCondition {
    static final ResourceConditionType<TagEmpty> TYPE = ResourceConditionType.create(new ResourceLocation("industrialnexus", "tag_empty"),
            ResourceLocation.CODEC.fieldOf("tag").xmap(TagEmpty::new, TagEmpty::tag));
    /** The tags that belong to the data files that are being read. The registries only get them afterwards. */
    public static volatile @Nullable TagManager current;

    @Override
    public ResourceConditionType<TagEmpty> getType() { return TYPE; }

    @Override
    public boolean test(@Nullable RegistryAccess registries) {
        TagManager tags = current;
        if (tags != null) for (TagManager.LoadResult<?> result : tags.getResult()) if (result.key().equals(Registry.ITEM_REGISTRY)) {
            var entries = result.tags().get(tag);
            return entries == null || entries.getValues().isEmpty();
        }
        return true;
    }
}
