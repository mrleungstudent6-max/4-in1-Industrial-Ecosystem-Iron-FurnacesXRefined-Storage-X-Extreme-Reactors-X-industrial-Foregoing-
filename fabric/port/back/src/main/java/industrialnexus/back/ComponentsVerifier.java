package industrialnexus.back;

import net.minecraft.world.item.ItemStack;

/** An item that gives its new stacks something. */
public interface ComponentsVerifier {
    default void verifyComponentsAfterLoad(ItemStack stack) {}
}
