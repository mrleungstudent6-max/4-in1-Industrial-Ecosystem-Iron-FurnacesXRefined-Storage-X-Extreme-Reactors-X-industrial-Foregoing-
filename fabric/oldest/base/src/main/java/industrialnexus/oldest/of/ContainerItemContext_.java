package industrialnexus.oldest.of;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.minecraft.world.item.ItemStack;

public final class ContainerItemContext_ {
    private ContainerItemContext_() {}

    public static ContainerItemContext withConstant(ItemStack stack) { return ContainerItemContext.withInitial(stack); }
}
