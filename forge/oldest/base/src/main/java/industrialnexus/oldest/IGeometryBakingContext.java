package industrialnexus.oldest;

import net.minecraftforge.client.model.IModelConfiguration;

/** The model file that a geometry was read from. */
public interface IGeometryBakingContext {
    String getModelName();

    static IGeometryBakingContext of(IModelConfiguration owner) { return owner::getModelName; }
}
