package industrialnexus.neo.mixin;

import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.BlockStateModelLoader;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @Shadow
    private void registerModelAndLoadDependencies(ModelResourceLocation id, UnbakedModel model) {}

    /** Before the parents of all models are looked up. */
    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;"))
    private void nexus$additional(BlockColors colors, ProfilerFiller profiler, Map<ResourceLocation, BlockModel> models, Map<ResourceLocation, List<BlockStateModelLoader.LoadedJson>> states, CallbackInfo info) {
        Set<ModelResourceLocation> added = new LinkedHashSet<>();
        ModLoader.post(new ModelEvent.RegisterAdditional(added));
        for (ModelResourceLocation id : added) registerModelAndLoadDependencies(id, ((ModelBakery) (Object) this).getModel(id.id()));
    }

    @Inject(method = "bakeModels", at = @At("TAIL"))
    private void nexus$baked(ModelBakery.TextureGetter textures, CallbackInfo info) { ModLoader.post(new ModelEvent.ModifyBakingResult(((ModelBakery) (Object) this).getBakedTopLevelModels())); }
}
