package industrialnexus.older.of;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Material;

public final class UnbakedModel_ {
    private UnbakedModel_() {}

    /** The game looks up the parents itself. */
    public static void resolveParents(UnbakedModel model, Function models) {}

    /** The pictures of a model that is made of others. */
    @SuppressWarnings("unchecked")
    public static Collection impl_getMaterials(UnbakedModel model, Function models, Set missing) {
        Set<Material> all = new LinkedHashSet<>();
        for (ResourceLocation id : model.getDependencies()) all.addAll(((UnbakedModel) models.apply(id)).getMaterials(models, missing));
        return all;
    }
}
