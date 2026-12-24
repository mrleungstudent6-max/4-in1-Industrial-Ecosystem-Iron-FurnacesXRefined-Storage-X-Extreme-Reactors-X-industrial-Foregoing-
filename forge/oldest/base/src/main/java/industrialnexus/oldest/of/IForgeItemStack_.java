package industrialnexus.oldest.of;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeItemStack;

public final class IForgeItemStack_ {
    private IForgeItemStack_() {}

    public static ItemStack getCraftingRemainingItem(IForgeItemStack stack) { return stack.getContainerItem(); }

    public static boolean hasCraftingRemainingItem(IForgeItemStack stack) { return stack.hasContainerItem(); }
}
