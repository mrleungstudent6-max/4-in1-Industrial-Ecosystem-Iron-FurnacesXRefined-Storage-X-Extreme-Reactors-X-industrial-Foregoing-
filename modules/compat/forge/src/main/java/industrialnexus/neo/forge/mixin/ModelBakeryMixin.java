package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.forge.client.ExtraModels;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @Inject(method = "bakeModels", at = @At("RETURN"))
    private void nexus$bake(ModelBakery.TextureGetter textures, CallbackInfo info) {
        ExtraModels.bake(ModelBakerImplInvoker.nexus$create((ModelBakery) (Object) this, textures, ModelResourceLocation.inventory(ResourceLocation.fromNamespaceAndPath("industrialnexus", "extra"))));
    }
}
