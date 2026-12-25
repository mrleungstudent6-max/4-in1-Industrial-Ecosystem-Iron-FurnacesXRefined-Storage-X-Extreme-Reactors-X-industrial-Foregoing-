package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import net.minecraft.client.resources.model.ModelBakery;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @ModifyReturnValue(method = "bakeModels", at = @At("RETURN"))
    private ModelBakery.BakingResult nexus$baked(ModelBakery.BakingResult result) {
        return ModLoader.post(new ModelEvent.ModifyBakingResult(result)).getBakingResult();
    }
}
