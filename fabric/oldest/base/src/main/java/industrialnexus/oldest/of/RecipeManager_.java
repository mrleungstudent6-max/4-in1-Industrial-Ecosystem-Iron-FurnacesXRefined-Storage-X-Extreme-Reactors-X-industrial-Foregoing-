package industrialnexus.oldest.of;

import industrialnexus.oldest.RecipeManager$CachedCheck;
import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public final class RecipeManager_ {
    private RecipeManager_() {}

    @SuppressWarnings("unchecked")
    public static RecipeManager$CachedCheck createCheck(RecipeType type) {
        return new RecipeManager$CachedCheck() {
            private @Nullable Recipe last;

            @Override
            public Optional getRecipeFor(Container input, Level level) {
                RecipeManager recipes = level.getRecipeManager();
                Recipe before = last;
                if (before != null && recipes.byKey(before.getId()).orElse(null) == before && before.matches(input, level)) return Optional.of(before);
                Optional found = recipes.getRecipeFor(type, input, level);
                if (found.isPresent()) last = (Recipe) found.get();
                return found;
            }
        };
    }
}
