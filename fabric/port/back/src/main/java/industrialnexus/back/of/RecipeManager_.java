package industrialnexus.back.of;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import industrialnexus.back.Inputs;
import industrialnexus.back.RecipeHolder;
import industrialnexus.back.RecipeInput;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class RecipeManager_ {
    private RecipeManager_() {}

    private static List all(Collection<? extends Recipe<?>> recipes) {
        List<RecipeHolder<?>> result = new ArrayList<>(recipes.size());
        for (Recipe<?> recipe : recipes) result.add(RecipeHolder.of(recipe));
        return result;
    }

    public static List getAllRecipesFor(RecipeManager manager, RecipeType type) { return all(manager.getAllRecipesFor(type)); }

    public static Collection getRecipes(RecipeManager manager) { return all(manager.getRecipes()); }

    public static Optional byKey(RecipeManager manager, ResourceLocation id) { return manager.byKey(id).map(RecipeHolder::of); }

    public static Optional getRecipeFor(RecipeManager manager, RecipeType type, RecipeInput input, Level level) { return input.isEmpty() ? Optional.empty() : ((Optional<Recipe<?>>) manager.getRecipeFor(type, Inputs.container(input), level)).map(RecipeHolder::of); }

    public static List getRecipesFor(RecipeManager manager, RecipeType type, RecipeInput input, Level level) { return all(manager.getRecipesFor(type, Inputs.container(input), level)); }

    public static Multimap byType(RecipeManager manager) {
        ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> result = ImmutableMultimap.builder();
        for (Recipe<?> recipe : manager.getRecipes()) result.put(recipe.getType(), RecipeHolder.of(recipe));
        return result.build();
    }
}
