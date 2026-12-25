package industrialnexus.models;

import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.world.item.ItemDisplayContext;

/** How an item is held and lit. */
public record ModelRenderProperties(BakedModel model) {
    public static ModelRenderProperties fromResolvedModel(ModelBaker baker, ResolvedModel model) {
        return new ModelRenderProperties(baker.bake(model.id(), BlockModelRotation.X0_Y0));
    }

    public ItemTransforms transforms() {
        return model.getTransforms();
    }

    public void applyToLayer(ItemLayer layer, ItemDisplayContext context) {
        layer.setProperties(model);
        layer.setTransform(transforms().getTransform(context));
    }
}
