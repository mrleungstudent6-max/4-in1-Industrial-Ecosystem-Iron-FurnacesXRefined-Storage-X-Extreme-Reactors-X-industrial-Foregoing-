package industrialnexus.back.of;

import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.resources.ResourceLocation;

public final class RecipeUnlockedTrigger_ {
    private RecipeUnlockedTrigger_() {}

    public static Criterion unlocked(ResourceLocation id) { return new Criterion(RecipeUnlockedTrigger.unlocked(id)); }
}
