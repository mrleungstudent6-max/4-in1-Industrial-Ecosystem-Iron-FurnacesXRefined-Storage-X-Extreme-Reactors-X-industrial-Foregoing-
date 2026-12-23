package industrialnexus.back.of;

import com.mojang.serialization.Codec;
import java.util.Collection;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.registration.IModIngredientRegistration;

@SuppressWarnings({"unchecked", "rawtypes"})
public final class IModIngredientRegistration_ {
    private IModIngredientRegistration_() {}

    public static void register(IModIngredientRegistration registration, IIngredientType type, Collection all, IIngredientHelper helper, IIngredientRenderer renderer, Codec codec) { registration.register(type, all, helper, renderer); }
}
