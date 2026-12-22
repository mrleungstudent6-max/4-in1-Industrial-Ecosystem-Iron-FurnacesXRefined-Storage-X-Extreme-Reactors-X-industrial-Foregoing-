package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.ext.IItemExt;
import industrialnexus.neo.ext.Overrides;
import industrialnexus.neo.neoforge.common.ItemAbility;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.extensions.IForgeItem;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Forge asks items much the same as NeoForge, with other methods. */
@Mixin(value = Item.class, priority = 900)
public abstract class ItemMixin implements IForgeItem {
    @Unique
    private static final Overrides NEXUS$ENCHANT = new Overrides(IItemExt.class, "supportsEnchantment", ItemStack.class, Holder.class);
    @Unique
    private static final Overrides NEXUS$REMAINDER = new Overrides(IItemExt.class, "getCraftingRemainder", ItemInstance.class);

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemStack stack) { return NEXUS$REMAINDER.in(this) ? ((IItemExt) this).getCraftingRemainder((ItemInstance) stack) : IForgeItem.super.getCraftingRemainder(stack); }

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Holder<Enchantment> enchantment) {
        return NEXUS$ENCHANT.in(this) ? ((IItemExt) this).supportsEnchantment(stack, enchantment) : IForgeItem.super.canApplyAtEnchantingTable(stack, enchantment);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction action) { return ((IItemExt) this).canPerformAction((ItemInstance) stack, ItemAbility.get(action.name())); }
}
