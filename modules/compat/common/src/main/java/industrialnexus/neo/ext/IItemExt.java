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
    default boolean hasCraftingRemainingItem(ItemStack stack) { return !Services.PLATFORM.remainder(stack).isEmpty(); }
    default ItemStack getCraftingRemainingItem(ItemStack stack) { return Services.PLATFORM.remainder(stack); }
    default int getBurnTime(ItemStack stack, @Nullable RecipeType<?> type) { return Services.PLATFORM.burnTime(stack); }
    default @Nullable FoodProperties getFoodProperties(ItemStack stack, @Nullable LivingEntity eater) { return stack.get(DataComponents.FOOD); }
    default boolean isBookEnchantable(ItemStack stack, ItemStack book) { return true; }
    default @Nullable String getCreatorModId(ItemStack stack) { return null; }
    default boolean canPerformAction(ItemStack stack, ItemAbility ability) { return false; }
    /** @return true to keep the arm still */
    default boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) { return onEntitySwing(stack, entity); }
    default boolean onEntitySwing(ItemStack stack, LivingEntity entity) { return false; }
    default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return !oldStack.equals(newStack); }
    /** Only asked for a stack without attributes of its own. */
    default ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) { return ((Item) this).getDefaultAttributeModifiers(); }
}
