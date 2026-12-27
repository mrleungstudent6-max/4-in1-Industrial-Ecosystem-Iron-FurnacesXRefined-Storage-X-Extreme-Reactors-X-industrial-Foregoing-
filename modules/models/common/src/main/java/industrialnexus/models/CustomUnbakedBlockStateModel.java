package industrialnexus.models;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.model.MultiVariant;
import net.minecraft.client.renderer.block.model.Variant;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

import java.util.AbstractList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** A kind of block model that block state files name by its "type". */
public interface CustomUnbakedBlockStateModel {
    interface Resolver {
        void markDependency(ResourceLocation model);
    }

    Map<ResourceLocation, MapCodec<? extends CustomUnbakedBlockStateModel>> KINDS = new ConcurrentHashMap<>();

    static void register(ResourceLocation id, MapCodec<? extends CustomUnbakedBlockStateModel> codec) {
        KINDS.put(id, codec);
    }

    MapCodec<? extends CustomUnbakedBlockStateModel> codec();

    void resolveDependencies(Resolver resolver);

    BlockStateModel bake(ModelBaker baker);

    /** The variants of the file, when they are of such a kind; everything else is for the game to read. */
    static @Nullable MultiVariant read(JsonElement json) {
        if (!json.isJsonObject() || !(json.getAsJsonObject().get("type") instanceof JsonElement type) || !type.isJsonPrimitive()) return null;
        ResourceLocation id = ResourceLocation.tryParse(type.getAsString());
        MapCodec<? extends CustomUnbakedBlockStateModel> codec = id == null ? null : KINDS.get(id);
        return codec == null ? null : new MultiVariant(new Holder(codec.codec().parse(JsonOps.INSTANCE, json).getOrThrow()));
    }

    /** Brings the model through the place that the game has for a list of variants. */
    final class Holder extends AbstractList<Variant> {
        private static final Variant NONE = new Variant(ResourceLocation.withDefaultNamespace("builtin/missing"), BlockModelRotation.X0_Y0.getRotation(), false, 1);
        private final CustomUnbakedBlockStateModel model;

        Holder(CustomUnbakedBlockStateModel model) {
            this.model = model;
        }

        public void resolve(UnbakedModel.Resolver resolver) {
            model.resolveDependencies(resolver::resolve);
        }

        public BlockStateModel bake(net.minecraft.client.resources.model.ModelBaker baker, java.util.function.Function<Material, net.minecraft.client.renderer.texture.TextureAtlasSprite> sprites) {
            return model.bake(ModelBaker.of(baker, sprites));
        }

        @Override
        public Variant get(int index) {
            return NONE;
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean equals(Object other) {
            return this == other;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }
}
