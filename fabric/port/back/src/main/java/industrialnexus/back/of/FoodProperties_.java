package industrialnexus.back.of;

import java.util.Optional;
import net.minecraft.world.food.FoodProperties;

public final class FoodProperties_ {
    private FoodProperties_() {}

    public static int nutrition(FoodProperties food) { return food.getNutrition(); }

    public static float saturation(FoodProperties food) { return food.getNutrition() * food.getSaturationModifier() * 2; }

    /** The item itself knows about its bowl here. */
    public static Optional usingConvertsTo(FoodProperties food) { return Optional.empty(); }
}
