package industrialnexus.back.of;

import com.google.common.collect.Multimap;
import industrialnexus.back.ItemAttributeModifiers;
import industrialnexus.back.StackAttributes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.extensions.IForgeItem;

public final class IForgeItem_ {
    private IForgeItem_() {}

    public static Multimap<Attribute, AttributeModifier> over_getAttributeModifiers__getDefaultAttributeModifiers(IForgeItem item, EquipmentSlot slot, ItemStack stack) { return ((StackAttributes) item).getDefaultAttributeModifiers(stack).in(slot); }

    public static ItemAttributeModifiers super_getDefaultAttributeModifiers(IForgeItem item, ItemStack stack) { return ItemAttributeModifiers.EMPTY; }
}
