// Written for Industrial Nexus (2026-12).
package com.buuz135.industrial.utils;

import com.buuz135.industrial.item.infinity.item.ItemInfinityDrill;
import com.buuz135.industrial.item.infinity.item.ItemInfinityHammer;
import com.buuz135.industrial.item.infinity.item.ItemInfinityLauncher;
import com.buuz135.industrial.item.infinity.item.ItemInfinitySaw;
import com.buuz135.industrial.item.infinity.item.ItemInfinityTrident;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

/** Whether an item can have an enchantment. Items cannot answer that themselves in Minecraft 1.21, only from 1.21.1 on. */
public final class EnchantmentSupport {
    private EnchantmentSupport() {
    }

    public static boolean of(ItemStack stack, Holder<Enchantment> enchantment) {
        Item item = stack.getItem();
        if (item instanceof ItemInfinityDrill tool) return tool.supportsEnchantment(stack, enchantment);
        if (item instanceof ItemInfinityHammer tool) return tool.supportsEnchantment(stack, enchantment);
        if (item instanceof ItemInfinityLauncher tool) return tool.supportsEnchantment(stack, enchantment);
        if (item instanceof ItemInfinitySaw tool) return tool.supportsEnchantment(stack, enchantment);
        if (item instanceof ItemInfinityTrident tool) return tool.supportsEnchantment(stack, enchantment);
        try {
            return stack.supportsEnchantment(enchantment);
        } catch (NoSuchMethodError e) {
            return stack.is(Items.ENCHANTED_BOOK) || enchantment.value().isSupportedItem(stack);
        }
    }
}
