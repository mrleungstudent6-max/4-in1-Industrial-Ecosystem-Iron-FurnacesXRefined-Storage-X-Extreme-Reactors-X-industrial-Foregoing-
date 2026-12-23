package industrialnexus.back;

import com.google.common.collect.MapMaker;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

/** The recipes of the modules do not know their names, but the game asks them. */
public final class RecipeIds {
    private static final ResourceLocation NONE = new ResourceLocation("industrialnexus", "unnamed");
    private static final Map<Recipe<?>, ResourceLocation> NAMES = new MapMaker().weakKeys().makeMap();
    private static final ThreadLocal<ResourceLocation> CURRENT = new ThreadLocal<>();

    private RecipeIds() {}

    /** The name of the recipe that is being read. */
    static ResourceLocation current() {
        ResourceLocation id = CURRENT.get();
        return id == null ? NONE : id;
    }

    public static ResourceLocation of(Recipe<?> recipe) { return NAMES.getOrDefault(recipe, NONE); }

    public static <T extends Recipe<?>> T read(ResourceLocation id, Supplier<T> reader) {
        CURRENT.set(id);
        try {
            T recipe = reader.get();
            NAMES.put(recipe, id);
            return recipe;
        } finally { CURRENT.remove(); }
    }
}
