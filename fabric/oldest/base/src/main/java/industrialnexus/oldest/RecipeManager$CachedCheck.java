package industrialnexus.oldest;

import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.Level;

/** Remembers the recipe that was found last, which is most often the next one too. */
public interface RecipeManager$CachedCheck<C extends Container, T extends Recipe<C>> {
    Optional<T> getRecipeFor(C input, Level level);
}
