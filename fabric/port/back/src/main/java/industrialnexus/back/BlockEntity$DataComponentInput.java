package industrialnexus.back;

import industrialnexus.back.of.ItemStack_;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record BlockEntity$DataComponentInput(ItemStack stack) {
    @SuppressWarnings("unchecked")
    public <T> @Nullable T get(DataComponentType<T> type) { return (T) ItemStack_.get(stack, type); }

    public Object getOrDefault(DataComponentType<?> type, Object other) { return ItemStack_.getOrDefault(stack, type, other); }
}
