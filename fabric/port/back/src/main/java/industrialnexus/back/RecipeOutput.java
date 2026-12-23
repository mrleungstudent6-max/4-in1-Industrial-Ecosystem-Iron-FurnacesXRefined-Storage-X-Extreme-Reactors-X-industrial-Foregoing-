package industrialnexus.back;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import org.jetbrains.annotations.Nullable;

/** Writes recipes while the mod is built, which does not happen in this version. */
public interface RecipeOutput {
    void accept(ResourceLocation id, Recipe<?> recipe, @Nullable AdvancementHolder advancement);

    Advancement.Builder advancement();
}
