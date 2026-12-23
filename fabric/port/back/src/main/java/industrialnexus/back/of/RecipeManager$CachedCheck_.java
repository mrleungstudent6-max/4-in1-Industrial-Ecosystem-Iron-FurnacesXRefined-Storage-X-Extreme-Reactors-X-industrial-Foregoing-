package industrialnexus.back.of;

import industrialnexus.back.Inputs;
import industrialnexus.back.RecipeHolder;
import industrialnexus.back.RecipeInput;
import java.util.Optional;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class RecipeManager$CachedCheck_ {
    private RecipeManager$CachedCheck_() {}

    public static Optional getRecipeFor(RecipeManager.CachedCheck check, RecipeInput input, Level level) { return input.isEmpty() ? Optional.empty() : ((Optional<Recipe<?>>) check.getRecipeFor(Inputs.container(input), level)).map(RecipeHolder::of); }
}
