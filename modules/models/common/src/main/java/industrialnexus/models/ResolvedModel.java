package industrialnexus.models;

import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;

/** A model that can be baked; its own textures are used. */
public record ResolvedModel(ResourceLocation id) {
    public QuadCollection bakeTopGeometry(ModelBaker baker, ModelState state) {
        return QuadCollection.of(baker.bake(id, state));
    }
}
