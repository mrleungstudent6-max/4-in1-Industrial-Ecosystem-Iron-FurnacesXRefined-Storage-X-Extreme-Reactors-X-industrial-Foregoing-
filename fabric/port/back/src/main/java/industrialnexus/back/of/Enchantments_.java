package industrialnexus.back.of;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;

public final class Enchantments_ {
    public static final ResourceKey CHANNELING = of(Enchantments.CHANNELING);
    public static final ResourceKey FLAME = of(Enchantments.FLAMING_ARROWS);
    public static final ResourceKey FORTUNE = of(Enchantments.BLOCK_FORTUNE);
    public static final ResourceKey LOOTING = of(Enchantments.MOB_LOOTING);
    public static final ResourceKey LOYALTY = of(Enchantments.LOYALTY);
    public static final ResourceKey RIPTIDE = of(Enchantments.RIPTIDE);
    public static final ResourceKey SHARPNESS = of(Enchantments.SHARPNESS);
    public static final ResourceKey SILK_TOUCH = of(Enchantments.SILK_TOUCH);
    public static final ResourceKey UNBREAKING = of(Enchantments.UNBREAKING);

    private Enchantments_() {}

    private static ResourceKey of(Enchantment enchantment) { return BuiltInRegistries.ENCHANTMENT.getResourceKey(enchantment).orElseThrow(); }
}
