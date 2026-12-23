package industrialnexus.back;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;

public final class EnchantmentTags {
    public static final TagKey<Enchantment> CURSE = TagKey.create(Registries.ENCHANTMENT, new ResourceLocation("curse"));

    private EnchantmentTags() {}
}
