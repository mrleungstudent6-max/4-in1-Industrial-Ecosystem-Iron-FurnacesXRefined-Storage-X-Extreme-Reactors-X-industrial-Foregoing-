package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import industrialnexus.neo.ext.BlockHooks;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    /** An item may make its attributes for each stack. */
    @WrapOperation(method = "forEachModifier*", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getOrDefault(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object nexus$attributes(ItemStack stack, DataComponentType<?> type, Object fallback, Operation<Object> original) {
        if (type == DataComponents.ATTRIBUTE_MODIFIERS && !stack.isEmpty() && BlockHooks.ATTRIBUTES.in(stack.getItem()) && stack.getComponentsPatch().get(type) == null) return stack.getItem().getDefaultAttributeModifiers(stack);
        return original.call(stack, type, fallback);
    }
}
