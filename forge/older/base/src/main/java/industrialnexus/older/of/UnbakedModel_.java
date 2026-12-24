package industrialnexus.older.of;

import java.util.HashSet;
import java.util.function.Function;
import net.minecraft.client.resources.model.UnbakedModel;

public final class UnbakedModel_ {
    private UnbakedModel_() {}

    /** A model finds its parents when it is asked for its pictures. */
    @SuppressWarnings("unchecked")
    public static void resolveParents(UnbakedModel model, Function models) { model.getMaterials(models, new HashSet<>()); }
}
