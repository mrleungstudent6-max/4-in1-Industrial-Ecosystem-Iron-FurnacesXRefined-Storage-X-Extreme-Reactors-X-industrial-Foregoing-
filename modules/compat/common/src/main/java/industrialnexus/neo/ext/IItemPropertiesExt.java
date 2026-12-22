package industrialnexus.neo.ext;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

public interface IItemPropertiesExt {
    default <T> Item.Properties component(Supplier<? extends DataComponentType<T>> type, T value) { return ((Item.Properties) this).component(type.get(), value); }
}
