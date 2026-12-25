package industrialnexus.models;

import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;

public final class SimpleModelWrapper {
    private SimpleModelWrapper() {
    }

    public static BlockModelPart bake(ModelBaker baker, ResourceLocation id, ModelState state) {
        return new BlockModelPart(baker.bake(id, state));
    }
}
