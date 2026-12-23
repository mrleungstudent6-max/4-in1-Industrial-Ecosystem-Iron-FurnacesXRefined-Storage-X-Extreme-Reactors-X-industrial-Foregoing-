package industrialnexus.neo.mixin;

import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import java.util.Collections;
import java.util.Map;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelManager.class)
public abstract class ModelManagerMixin {
    @Shadow
    private Map<ModelResourceLocation, BakedModel> bakedRegistry;

    @Inject(method = "apply", at = @At("TAIL"))
    private void nexus$completed(ModelManager.ReloadState state, ProfilerFiller profiler, CallbackInfo info) { ModLoader.post(new ModelEvent.BakingCompleted((ModelManager) (Object) this, Collections.unmodifiableMap(bakedRegistry), state.modelBakery())); }
}
