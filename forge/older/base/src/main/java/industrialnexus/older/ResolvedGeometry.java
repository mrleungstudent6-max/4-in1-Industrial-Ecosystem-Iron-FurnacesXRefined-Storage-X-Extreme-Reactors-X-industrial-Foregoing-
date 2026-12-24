package industrialnexus.older;

import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

/** Before newer versions models find their parents when the game asks what they are made of. What pictures there are is said by Sprites. */
public interface ResolvedGeometry<T extends IUnbakedGeometry<T>> extends IUnbakedGeometry<T> {
    default void resolveParents(Function<ResourceLocation, UnbakedModel> models, IGeometryBakingContext context) {}

    @Override
    default Collection<Material> getMaterials(IGeometryBakingContext context, Function<ResourceLocation, UnbakedModel> models, Set<Pair<String, String>> missing) {
        resolveParents(models, context);
        return List.of();
    }
}
