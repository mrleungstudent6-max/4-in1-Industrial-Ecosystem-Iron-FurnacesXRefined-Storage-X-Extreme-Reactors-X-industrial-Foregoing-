package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Methods that NeoForge adds to item stacks. */
public interface IItemStackExt {
    default <T> @Nullable T set(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<T>> type, @Nullable T value) { return ((ItemStack) this).set(type.get(), value); }

    default <T> @Nullable T remove(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<? extends T>> type) { return ((ItemStack) this).remove(type.get()); }

    default <T, C extends @Nullable Object> @Nullable T getCapability(ItemCapability<T, C> capability, C context) { return capability.getCapability((ItemStack) this, context); }

    default <T> @Nullable T getCapability(ItemCapability<T, @Nullable Void> capability) { return capability.getCapability((ItemStack) this, null); }

    default int getBurnTime(net.minecraft.world.item.crafting.@Nullable RecipeType<?> type, net.minecraft.world.level.block.entity.FuelValues fuels) {
        ItemStack stack = (ItemStack) this;
        return stack.isEmpty() ? 0 : fuels.burnDuration(stack);
    }

    default ItemStack getCraftingRemainder() { return ((ItemStack) this).getItem().getCraftingRemainder((ItemStack) this); }

    default boolean supportsEnchantment(net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment) { return ((ItemStack) this).getItem().supportsEnchantment((ItemStack) this, enchantment); }
}
