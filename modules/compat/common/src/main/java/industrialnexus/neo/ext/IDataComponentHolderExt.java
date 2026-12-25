package industrialnexus.neo.ext;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentType;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

/** Methods that NeoForge adds to everything with data components. */
public interface IDataComponentHolderExt {
    private DataComponentHolder self() { return (DataComponentHolder) this; }

    default <T> @Nullable T get(Supplier<? extends DataComponentType<? extends T>> type) { return self().get(type.get()); }

    default <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T value) { return self().getOrDefault(type.get(), value); }

    default boolean has(Supplier<? extends DataComponentType<?>> type) { return self().get(type.get()) != null; }
}
