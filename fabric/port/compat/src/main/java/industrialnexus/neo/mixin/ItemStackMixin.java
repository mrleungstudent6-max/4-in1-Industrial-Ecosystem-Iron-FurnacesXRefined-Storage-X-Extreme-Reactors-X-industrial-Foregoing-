package industrialnexus.neo.mixin;

import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import industrialnexus.neo.ext.BlockHooks;
import industrialnexus.neo.ext.IItemExt;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    /** An item may make its attributes for each stack. */
    @WrapOperation(method = "getAttributeModifiers", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;getDefaultAttributeModifiers(Lnet/minecraft/world/entity/EquipmentSlot;)Lcom/google/common/collect/Multimap;"), require = 0)
    private Multimap<Attribute, AttributeModifier> nexus$attributes(Item item, EquipmentSlot slot, Operation<Multimap<Attribute, AttributeModifier>> original) {
        if (BlockHooks.ATTRIBUTES.in(item)) return ((IItemExt) item).getDefaultAttributeModifiers((ItemStack) (Object) this).in(slot);
        return original.call(item, slot);
    }
}
