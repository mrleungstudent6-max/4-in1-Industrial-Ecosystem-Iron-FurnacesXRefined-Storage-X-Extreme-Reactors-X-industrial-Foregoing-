package industrialnexus.neo.ext;

import net.minecraft.util.context.ContextKey;
import org.jspecify.annotations.Nullable;

import java.util.Map;

/** Extra values that mods keep in what is drawn of an entity. */
public interface IEntityRenderStateExt {
    default Map<ContextKey<?>, Object> nexus$renderData() { throw new AssertionError(); }

    @SuppressWarnings("unchecked")
    default <T> @Nullable T getRenderData(ContextKey<T> key) { return (T) nexus$renderData().get(key); }

    default <T> void setRenderData(ContextKey<T> key, @Nullable T value) {
        if (value == null) nexus$renderData().remove(key);
        else nexus$renderData().put(key, value);
    }
}
