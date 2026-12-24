package industrialnexus.oldest;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.client.model.IModelConfiguration;
import net.minecraftforge.client.model.IModelLoader;
import net.minecraftforge.client.model.geometry.IModelGeometry;

public interface IGeometryLoader<T extends IUnbakedGeometry<T>> {
    T read(JsonObject json, JsonDeserializationContext context);

    /** The same for Forge of 1.18.2. */
    record Old(IGeometryLoader<?> loader) implements IModelLoader<Old.Geometry> {
        @Override
        public Geometry read(JsonDeserializationContext context, JsonObject json) { return new Geometry(loader.read(json, context)); }

        @Override
        public void onResourceManagerReload(ResourceManager resources) {}

        record Geometry(IUnbakedGeometry<?> geometry) implements IModelGeometry<Geometry> {
            @Override
            public BakedModel bake(IModelConfiguration owner, ModelBakery bakery, Function<Material, TextureAtlasSprite> sprites, ModelState state, ItemOverrides overrides, ResourceLocation id) {
                return geometry.bake(IGeometryBakingContext.of(owner), bakery, sprites, state, overrides, id);
            }

            @Override
            public Collection<Material> getTextures(IModelConfiguration owner, Function<ResourceLocation, UnbakedModel> models, Set<Pair<String, String>> missing) {
                return geometry.getMaterials(IGeometryBakingContext.of(owner), models, missing);
            }
        }
    }
}
