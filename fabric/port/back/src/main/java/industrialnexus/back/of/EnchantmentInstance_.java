package industrialnexus.back.of;

import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

public final class EnchantmentInstance_ {
    private EnchantmentInstance_() {}

    public static EnchantmentInstance make(Holder enchantment, int level) { return new EnchantmentInstance((Enchantment) enchantment.value(), level); }
}
