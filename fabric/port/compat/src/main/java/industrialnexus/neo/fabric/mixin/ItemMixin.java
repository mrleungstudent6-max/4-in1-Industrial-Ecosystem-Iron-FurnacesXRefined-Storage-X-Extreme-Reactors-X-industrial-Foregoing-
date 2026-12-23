package industrialnexus.neo.fabric.mixin;

import industrialnexus.neo.ext.IItemExt;
import industrialnexus.neo.ext.Overrides;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = Item.class, priority = 900)
public abstract class ItemMixin implements FabricItem {
    @Unique
    private static final Overrides NEXUS$SWAP = new Overrides(IItemExt.class, "shouldCauseReequipAnimation", ItemStack.class, ItemStack.class, boolean.class);

    @Override
    public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return !NEXUS$SWAP.in(this) || ((IItemExt) this).shouldCauseReequipAnimation(oldStack, newStack, false);
    }
}
