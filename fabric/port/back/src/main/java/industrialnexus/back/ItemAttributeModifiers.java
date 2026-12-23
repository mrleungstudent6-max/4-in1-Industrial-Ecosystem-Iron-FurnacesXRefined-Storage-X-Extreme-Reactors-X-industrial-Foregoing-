package industrialnexus.back;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public record ItemAttributeModifiers(List<Entry> modifiers) {
    public static final ItemAttributeModifiers EMPTY = new ItemAttributeModifiers(List.of());

    public record Entry(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {}

    public ItemAttributeModifiers withModifierAdded(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        List<Entry> all = new ArrayList<>(modifiers);
        all.removeIf(e -> e.modifier.getId().equals(modifier.getId()));
        all.add(new Entry(attribute, modifier, slot));
        return new ItemAttributeModifiers(all);
    }

    public Multimap<Attribute, AttributeModifier> in(EquipmentSlot slot) {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> result = ImmutableMultimap.builder();
        for (Entry e : modifiers) if (e.slot.test(slot)) result.put(e.attribute.value(), e.modifier);
        return result.build();
    }
}
