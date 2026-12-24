package industrialnexus.oldest;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraftforge.client.model.data.IModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

/** What a block entity tells the model of its block. It does not change. */
public final class ModelData implements IModelData {
    public static final ModelData EMPTY = builder().build();
    private final Map<ModelProperty<?>, Object> values;

    private ModelData(Map<ModelProperty<?>, Object> values) { this.values = values; }

    public static Builder builder() { return new Builder(); }

    public boolean has(ModelProperty<?> property) { return values.containsKey(property); }

    @SuppressWarnings("unchecked")
    public <T> @Nullable T get(ModelProperty<T> property) { return (T) values.get(property); }

    @Override
    public boolean hasProperty(ModelProperty<?> property) { return has(property); }

    @Override
    public <T> @Nullable T getData(ModelProperty<T> property) { return get(property); }

    @Override
    public <T> @Nullable T setData(ModelProperty<T> property, T value) { return null; }

    public static final class Builder {
        private final Map<ModelProperty<?>, Object> values = new IdentityHashMap<>();

        private Builder() {}

        public <T> Builder with(ModelProperty<T> property, T value) {
            values.put(property, value);
            return this;
        }

        public ModelData build() { return new ModelData(new IdentityHashMap<>(values)); }
    }
}
