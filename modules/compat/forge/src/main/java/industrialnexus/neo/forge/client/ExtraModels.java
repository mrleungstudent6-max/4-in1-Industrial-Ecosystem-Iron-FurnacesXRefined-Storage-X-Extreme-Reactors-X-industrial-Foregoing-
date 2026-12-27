package industrialnexus.neo.forge.client;

import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/** Models that belong to no block or item. */
public final class ExtraModels {
    private static volatile Set<ResourceLocation> ids = Set.of();
    private static volatile Map<ResourceLocation, BakedModel> baked = Map.of();

    private ExtraModels() {}

    /** A model that shows nothing, but needs all of these. */
    public static UnbakedModel discover() {
        Set<ResourceLocation> models = new HashSet<>();
        ModLoader.post(new ModelEvent.RegisterAdditional(models::add));
        ids = models;
        return new UnbakedModel() {
            @Override
            public void resolveDependencies(Resolver resolver) { models.forEach(resolver::resolve); }

            @Override
            public BakedModel bake(ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state) { return industrialnexus.models.FixedModel.EMPTY; }
        };
    }

    public static void bake(ModelBaker baker) {
        Map<ResourceLocation, BakedModel> result = new HashMap<>();
        for (ResourceLocation id : ids) result.put(id, baker.bake(id, BlockModelRotation.X0_Y0));
        baked = result;
    }

    static BakedModel get(ResourceLocation id) {
        BakedModel model = baked.get(id);
        return model == null ? Minecraft.getInstance().getModelManager().getMissingModel() : model;
    }
}
