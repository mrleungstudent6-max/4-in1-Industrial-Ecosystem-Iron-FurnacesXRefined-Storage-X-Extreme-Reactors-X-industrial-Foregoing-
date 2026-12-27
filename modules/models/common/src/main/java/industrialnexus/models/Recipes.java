package industrialnexus.models;

import industrialnexus.models.mixin.RecipeManagerAccessor;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;

/** All recipes by their type; NeoForge for Minecraft 1.21.2 has no way to them. */
public final class Recipes {
    private Recipes() {}

    public static RecipeMap of(RecipeManager manager) {
        return ((RecipeManagerAccessor) manager).nexus$recipes();
    }
}
