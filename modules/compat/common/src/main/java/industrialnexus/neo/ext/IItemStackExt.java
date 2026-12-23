package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jetbrains.annotations.Nullable;

/** Methods that NeoForge adds to item stacks. */
public interface IItemStackExt {
    private ItemStack self() { return (ItemStack) this; }

    default <T> @Nullable T get(Supplier<? extends DataComponentType<? extends T>> type) { return self().get(type.get()); }
    default <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T value) { return self().getOrDefault(type.get(), value); }
    default boolean has(Supplier<? extends DataComponentType<?>> type) { return self().has(type.get()); }
    default <T> @Nullable T set(Supplier<? extends DataComponentType<? super T>> type, @Nullable T value) { return put(type.get(), value); }
    @SuppressWarnings("unchecked")
    private <T> @Nullable T put(DataComponentType<? super T> type, @Nullable T value) { return (T) self().set(type, value); }
    default <T> @Nullable T remove(Supplier<? extends DataComponentType<? extends T>> type) { return self().remove(type.get()); }
    default <T, C> @Nullable T getCapability(ItemCapability<T, C> capability, C context) { return capability.getCapability(self(), context); }
    default <T> @Nullable T getCapability(ItemCapability<T, Void> capability) { return capability.getCapability(self(), null); }
    default boolean supportsEnchantment(Holder<Enchantment> enchantment) { return self().getItem().supportsEnchantment(self(), enchantment); }
    default int getEnchantmentLevel(Holder<Enchantment> enchantment) { return EnchantmentHelper.getItemEnchantmentLevel(enchantment, self()); }
    default @Nullable FoodProperties getFoodProperties(@Nullable LivingEntity eater) { return self().getItem().getFoodProperties(self(), eater); }
    default boolean isBookEnchantable(ItemStack book) { return self().getItem().isBookEnchantable(self(), book); }
    default int getBurnTime(@Nullable RecipeType<?> type) { return self().isEmpty() ? 0 : self().getItem().getBurnTime(self(), type); }
    default boolean hasCraftingRemainingItem() { return self().getItem().hasCraftingRemainingItem(self()); }
    default ItemStack getCraftingRemainingItem() { return self().getItem().getCraftingRemainingItem(self()); }
}
