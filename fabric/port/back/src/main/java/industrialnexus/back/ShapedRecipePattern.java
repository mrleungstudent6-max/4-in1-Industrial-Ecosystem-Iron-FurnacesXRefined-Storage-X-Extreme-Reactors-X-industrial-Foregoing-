package industrialnexus.back;

import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;

@SuppressWarnings("OptionalUsedAsFieldOrParameterType")
public record ShapedRecipePattern(int width, int height, NonNullList<Ingredient> ingredients, Optional<Object> data) {}
