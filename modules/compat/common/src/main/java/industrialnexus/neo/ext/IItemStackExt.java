package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Methods that NeoForge adds to item stacks. */
public interface IItemStackExt {
    default <T, C extends @Nullable Object> @Nullable T getCapability(ItemCapability<T, C> capability, C context) { return capability.getCapability((ItemStack) this, context); }

    default <T> @Nullable T getCapability(ItemCapability<T, @Nullable Void> capability) { return capability.getCapability((ItemStack) this, null); }
}
