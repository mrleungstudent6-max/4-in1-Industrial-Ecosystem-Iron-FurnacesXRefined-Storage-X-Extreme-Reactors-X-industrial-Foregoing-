package industrialnexus.back.of;

import com.mojang.serialization.Codec;
import industrialnexus.back.Enchantment$EnchantmentDefinition;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public final class Enchantment_ {
    public static final Codec CODEC = BuiltInRegistries.ENCHANTMENT.holderByNameCodec();

    private Enchantment_() {}

    public static boolean areCompatible(Holder a, Holder b) { return a.value() != b.value() && ((Enchantment) a.value()).isCompatibleWith((Enchantment) b.value()); }

    public static Enchantment$EnchantmentDefinition definition(Enchantment enchantment) { return new Enchantment$EnchantmentDefinition(enchantment.getRarity().getWeight()); }

    public static int getAnvilCost(Enchantment enchantment) {
        return switch (enchantment.getRarity()) {
            case COMMON -> 1;
            case UNCOMMON -> 2;
            case RARE -> 4;
            case VERY_RARE -> 8;
        };
    }

    public static boolean isSupportedItem(Enchantment enchantment, ItemStack stack) { return enchantment.canEnchant(stack); }
}
