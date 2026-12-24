package industrialnexus.oldest.of;

import mezz.jei.api.ingredients.IIngredientHelper;

public final class IIngredientHelper_ {
    private IIngredientHelper_() {}

    public static String impl_getModId(IIngredientHelper helper, Object ingredient) { return helper.getResourceLocation(ingredient).getNamespace(); }

    public static String impl_getResourceId(IIngredientHelper helper, Object ingredient) { return helper.getResourceLocation(ingredient).getPath(); }
}
