package industrialnexus.back.of;

import industrialnexus.back.ModelBakery$TextureGetter;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;

public final class ModelBakery$ModelBakerImpl_ {
    private ModelBakery$ModelBakerImpl_() {}

    public static ModelBaker make(ModelBakery bakery, ModelBakery$TextureGetter textures, ModelResourceLocation id) { return bakery.new ModelBakerImpl((model, material) -> textures.get(id, material), id); }
}
