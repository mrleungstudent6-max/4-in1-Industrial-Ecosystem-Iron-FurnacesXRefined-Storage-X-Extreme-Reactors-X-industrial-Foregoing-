package industrialnexus.back.of;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;

public final class Tier_ {
    private Tier_() {}

    /** Empty for the best tools, like in the game itself. */
    public static TagKey getIncorrectBlocksForDrops(Tier tier) { return TagKey.create(Registries.BLOCK, new ResourceLocation("industrialnexus", "incorrect_for_level_" + tier.getLevel() + "_tool")); }
}
