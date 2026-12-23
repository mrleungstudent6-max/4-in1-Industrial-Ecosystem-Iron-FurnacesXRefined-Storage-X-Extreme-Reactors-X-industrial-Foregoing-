package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.ItemAbility;
import industrialnexus.neo.platform.Services;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

/** Methods that NeoForge adds to items. The bundled mods override them; {@link BlockHooks} tells where vanilla asks. */
public interface IItemExt {
    default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) { return stack.is(Items.ENCHANTED_BOOK) || enchantment.value().isSupportedItem(stack); }
    default @Nullable FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity eater) { return stack.get(DataComponents.FOOD); }
    default boolean canPerformAction(ItemStack stack, ItemAbility ability) { return false; }
}
