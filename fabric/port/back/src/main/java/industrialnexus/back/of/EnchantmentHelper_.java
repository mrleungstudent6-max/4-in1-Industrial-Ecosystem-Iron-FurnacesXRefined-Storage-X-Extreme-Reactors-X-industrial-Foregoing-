package industrialnexus.back.of;

import industrialnexus.back.DataComponentType;
import industrialnexus.back.DataComponents;
import industrialnexus.back.ItemEnchantments;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public final class EnchantmentHelper_ {
    private EnchantmentHelper_() {}

    public static void doPostAttackEffects(ServerLevel level, Entity target, DamageSource source) {
        if (!(source.getEntity() instanceof LivingEntity attacker)) return;
        if (target instanceof LivingEntity hurt) EnchantmentHelper.doPostHurtEffects(hurt, attacker);
        EnchantmentHelper.doPostDamageEffects(attacker, target);
    }

    public static void doPostAttackEffectsWithItemSource(ServerLevel level, Entity target, DamageSource source, @Nullable ItemStack weapon) { doPostAttackEffects(level, target, source); }

    /** Every enchantment that may come by chance. */
    public static ItemStack enchantItem(RandomSource random, ItemStack stack, int level, RegistryAccess registries, Optional from) { return EnchantmentHelper.enchantItem(random, stack, level, true); }

    public static DataComponentType getComponentType(ItemStack stack) { return stack.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS; }

    public static ItemEnchantments getEnchantmentsForCrafting(ItemStack stack) { return (ItemEnchantments) ItemStack_.getOrDefault(stack, getComponentType(stack), ItemEnchantments.EMPTY); }

    public static void setEnchantments(ItemStack stack, ItemEnchantments enchantments) { ItemStack_.set(stack, getComponentType(stack), enchantments); }

    public static int getItemEnchantmentLevel(Holder enchantment, ItemStack stack) { return EnchantmentHelper.getItemEnchantmentLevel((Enchantment) enchantment.value(), stack); }

    public static float modifyDamage(ServerLevel level, ItemStack stack, Entity target, DamageSource source, float damage) { return damage + EnchantmentHelper.getDamageBonus(stack, target instanceof LivingEntity l ? l.getMobType() : MobType.UNDEFINED); }
}
