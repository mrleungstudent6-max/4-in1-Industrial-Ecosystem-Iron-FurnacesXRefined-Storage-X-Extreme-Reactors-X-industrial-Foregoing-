package industrialnexus.neo.mixin;

import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @Shadow
    @Final
    private Map<ResourceLocation, UnbakedModel> unbakedCache;
    @Shadow
    @Final
    private Map<ResourceLocation, UnbakedModel> topLevelModels;

    /** Before the parents of all models are looked up. */
    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;", ordinal = 0))
    private void nexus$additional(BlockColors colors, ProfilerFiller profiler, Map<ResourceLocation, BlockModel> models, Map<ResourceLocation, List<ModelBakery.LoadedJson>> states, CallbackInfo info) {
        Set<ModelResourceLocation> added = new LinkedHashSet<>();
        ModLoader.post(new ModelEvent.RegisterAdditional((Set) added));
        for (ModelResourceLocation id : added) {
            UnbakedModel model = ((ModelBakery) (Object) this).getModel(new ResourceLocation(id.getNamespace(), id.getPath()));
            unbakedCache.put(id, model);
            topLevelModels.put(id, model);
        }
    }

    /** Other mods also have models here whose names say no variant, and which are not of the kind that listeners expect. */
    @Inject(method = "bakeModels", at = @At("TAIL"))
    private void nexus$baked(BiFunction<ResourceLocation, Material, TextureAtlasSprite> textures, CallbackInfo info) {
        Map<ResourceLocation, BakedModel> all = ((ModelBakery) (Object) this).getBakedTopLevelModels();
        Map<ResourceLocation, BakedModel> named = new HashMap<>();
        all.forEach((id, model) -> { if (id instanceof ModelResourceLocation) named.put(id, model); });
        ModLoader.post(new ModelEvent.ModifyBakingResult((Map) named));
        all.putAll(named);
    }
}
