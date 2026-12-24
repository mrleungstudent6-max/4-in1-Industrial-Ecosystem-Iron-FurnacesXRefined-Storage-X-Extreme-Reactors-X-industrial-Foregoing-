package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.common.ItemAbility;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;

/** Methods that NeoForge adds to items. The bundled mods override them; {@link ItemHooks} tells where vanilla asks. */
public interface IItemExt {
    default boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) { return stack.is(Items.ENCHANTED_BOOK) || enchantment.value().isSupportedItem(stack); }

    default @Nullable ItemStackTemplate getCraftingRemainder(ItemInstance instance) { return ((Item) this).getCraftingRemainder(); }

    /** @return ticks, or -1 to leave it to vanilla */
    default int getBurnTime(ItemStack stack, net.minecraft.world.item.crafting.@Nullable RecipeType<?> type, net.minecraft.world.level.block.entity.FuelValues fuels) { return -1; }

    default @Nullable String getCreatorModId(net.minecraft.core.HolderLookup.@Nullable Provider registries, ItemStack stack) { return null; }

    default boolean canPerformAction(ItemInstance stack, ItemAbility ability) { return false; }

    /** @return true to keep the arm still */
    default boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) { return false; }

    default boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) { return !oldStack.equals(newStack); }

    /** Only asked for a stack without attributes of its own. */
    default ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) { return ItemAttributeModifiers.EMPTY; }
}
