package industrialnexus.back.of;

import industrialnexus.back.DataComponentType;
import industrialnexus.back.DefaultComponents;
import net.minecraft.world.item.Item;

public final class Item$Properties_ {
    private Item$Properties_() {}

    public static Item.Properties component(Item.Properties properties, DataComponentType type, Object value) {
        DefaultComponents.want(properties, type, value);
        return properties;
    }
}
