package industrialnexus.older;

import java.util.function.Function;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;

public record ModelResolver$Context(ResourceLocation id, Function<ResourceLocation, UnbakedModel> models) {
    public UnbakedModel getOrLoadModel(ResourceLocation id) { return models.apply(id); }
}
