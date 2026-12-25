package industrialnexus.neo.ext;

import industrialnexus.neo.platform.ClientPlatform;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;

/** What NeoForge adds to the keeper of the models. */
public interface IModelManagerExt {
    /** A model that belongs to no block or item. */
    default BakedModel getStandaloneModel(ResourceLocation id) { return ClientPlatform.get().standaloneModel(id); }
}
