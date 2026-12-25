package industrialnexus.neo.fabric;

import java.util.Set;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

/** Fabric only asks whether a tag exists, but an ingredient also needs something in it. */
public record TagEmpty(ResourceLocation tag) implements ResourceCondition {
    static final ResourceConditionType<TagEmpty> TYPE = ResourceConditionType.create(ResourceLocation.fromNamespaceAndPath("industrialnexus", "tag_empty"),
            ResourceLocation.CODEC.fieldOf("tag").xmap(TagEmpty::new, TagEmpty::tag));
    /** Item tags with something in them, as of the last time that tags were read. The tags themselves are only filled after the data files were read. */
    public static volatile Set<ResourceLocation> filled = Set.of();

    @Override
    public ResourceConditionType<TagEmpty> getType() { return TYPE; }

    @Override
    public boolean test(RegistryOps.@Nullable RegistryInfoLookup registries) { return !filled.contains(tag); }
}
