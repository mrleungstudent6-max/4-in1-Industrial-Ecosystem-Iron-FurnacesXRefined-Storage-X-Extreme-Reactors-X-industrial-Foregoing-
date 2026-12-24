package industrialnexus.neo.fabric.mixin;

import industrialnexus.neo.ext.IItemExt;
import industrialnexus.neo.ext.Overrides;
import net.fabricmc.fabric.api.item.v1.EnchantingContext;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Fabric has methods of its own for some of what the bundled items decide. */
@Mixin(value = Item.class, priority = 900)
public abstract class ItemMixin implements FabricItem {
    @Unique
    private static final Overrides NEXUS$ENCHANT = new Overrides(IItemExt.class, "supportsEnchantment", ItemStack.class, Holder.class);
    @Unique
    private static final Overrides NEXUS$SWAP = new Overrides(IItemExt.class, "shouldCauseReequipAnimation", ItemStack.class, ItemStack.class, boolean.class);

    @Override
    public @Nullable ItemStackTemplate getCraftingRemainder(ItemStack stack) { return ((IItemExt) this).getCraftingRemainder((ItemInstance) stack); }

    @Override
    public boolean canBeEnchantedWith(ItemStack stack, Holder<Enchantment> enchantment, EnchantingContext context) {
        return NEXUS$ENCHANT.in(this) ? ((IItemExt) this).supportsEnchantment(stack, enchantment) : FabricItem.super.canBeEnchantedWith(stack, enchantment, context);
    }

    @Override
    public String getCreatorNamespace(ItemStack stack) {
        String creator = ((IItemExt) this).getCreatorModId(null, stack);
        return creator != null ? creator : FabricItem.super.getCreatorNamespace(stack);
    }

    @Override
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return !NEXUS$SWAP.in(this) || ((IItemExt) this).shouldCauseReequipAnimation(oldStack, newStack, false);
    }
}
