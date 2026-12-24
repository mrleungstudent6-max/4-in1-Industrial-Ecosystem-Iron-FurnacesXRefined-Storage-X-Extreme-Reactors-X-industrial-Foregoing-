package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.ext.IItemExt;
import industrialnexus.neo.ext.Overrides;
import industrialnexus.neo.neoforge.common.ItemAbility;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraftforge.common.ToolAction;
import net.minecraftforge.common.extensions.IForgeItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Forge asks items much the same as NeoForge, with other methods. */
@Mixin(value = Item.class, priority = 900)
public abstract class ItemMixin implements IForgeItem {
    @Unique
    private static final Overrides NEXUS$ENCHANT = new Overrides(IItemExt.class, "supportsEnchantment", ItemStack.class, Holder.class);

    @Override
    public boolean canApplyAtEnchantingTable(ItemStack stack, Holder<Enchantment> enchantment) {
        return NEXUS$ENCHANT.in(this) ? ((IItemExt) this).supportsEnchantment(stack, enchantment) : IForgeItem.super.canApplyAtEnchantingTable(stack, enchantment);
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ToolAction action) { return ((IItemExt) this).canPerformAction(stack, ItemAbility.get(action.name())); }
}
