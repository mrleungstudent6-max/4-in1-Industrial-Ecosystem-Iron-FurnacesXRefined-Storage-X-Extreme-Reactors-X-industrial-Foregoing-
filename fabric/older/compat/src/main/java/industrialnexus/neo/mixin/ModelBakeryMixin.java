package industrialnexus.neo.mixin;

import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.texture.AtlasSet;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ModelBakery.class)
public abstract class ModelBakeryMixin {
    @Shadow
    @Final
    private Map<ResourceLocation, UnbakedModel> unbakedCache;
    @Shadow
    @Final
    private Map<ResourceLocation, UnbakedModel> topLevelModels;

    /** Before the textures of all models are looked up. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "<init>", at = @At(value = "INVOKE", target = "Ljava/util/Map;values()Ljava/util/Collection;", ordinal = 0))
    private void nexus$additional(ResourceManager resources, BlockColors colors, ProfilerFiller profiler, int mipmaps, CallbackInfo info) {
        Set<ModelResourceLocation> added = new LinkedHashSet<>();
        ModLoader.post(new ModelEvent.RegisterAdditional((Set) added));
        for (ModelResourceLocation id : added) {
            UnbakedModel model = ((ModelBakery) (Object) this).getModel(new ResourceLocation(id.getNamespace(), id.getPath()));
            unbakedCache.put(id, model);
            topLevelModels.put(id, model);
        }
    }

    /** Other mods also have models here whose names say no variant, and which are not of the kind that listeners expect. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "uploadTextures", at = @At("TAIL"))
    private void nexus$baked(TextureManager textures, ProfilerFiller profiler, CallbackInfoReturnable<AtlasSet> info) {
        Map<ResourceLocation, BakedModel> all = ((ModelBakery) (Object) this).getBakedTopLevelModels();
        Map<ResourceLocation, BakedModel> named = new HashMap<>();
        all.forEach((id, model) -> { if (id instanceof ModelResourceLocation) named.put(id, model); });
        ModLoader.post(new ModelEvent.ModifyBakingResult((Map) named));
        all.putAll(named);
    }
}
