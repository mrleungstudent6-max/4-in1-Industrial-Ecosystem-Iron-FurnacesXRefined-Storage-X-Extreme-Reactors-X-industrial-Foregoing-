package industrialnexus.back.of;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

public final class ModelResourceLocation_ {
    private ModelResourceLocation_() {}

    public static ResourceLocation id(ModelResourceLocation id) { return new ResourceLocation(id.getNamespace(), id.getPath()); }
}
