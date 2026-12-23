package industrialnexus.back.of;

import java.util.Optional;
import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.HolderSet;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class DefaultedRegistry_ {
    private DefaultedRegistry_() {}

    public static Optional getRandomElementOf(DefaultedRegistry registry, TagKey tag, RandomSource random) { return registry.getTag(tag).flatMap(set -> ((HolderSet) set).getRandomElement(random)); }
}
