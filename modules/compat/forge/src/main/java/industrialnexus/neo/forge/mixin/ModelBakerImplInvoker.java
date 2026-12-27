package industrialnexus.neo.forge.mixin;

import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ModelBakery.ModelBakerImpl.class)
public interface ModelBakerImplInvoker {
    @Invoker("<init>")
    static ModelBakery.ModelBakerImpl nexus$create(ModelBakery bakery, ModelBakery.TextureGetter textures, ModelResourceLocation name) {
        throw new AssertionError();
    }
}
