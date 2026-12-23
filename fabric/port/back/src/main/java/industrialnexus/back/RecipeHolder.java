package industrialnexus.back;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.Nullable;

/** A recipe with its name, which it has itself here. */
public record RecipeHolder<T extends Recipe<?>>(ResourceLocation id, T value) {
    public static <T extends Recipe<?>> RecipeHolder<T> of(T recipe) { return new RecipeHolder<>(recipe.getId(), recipe); }

    public static @Nullable RecipeHolder<?> ofNullable(@Nullable Recipe<?> recipe) { return recipe == null ? null : of(recipe); }

    @Override
    public boolean equals(Object o) { return o instanceof RecipeHolder<?> r && r.id.equals(id); }

    @Override
    public int hashCode() { return id.hashCode(); }

    @Override
    public String toString() { return id.toString(); }
}
