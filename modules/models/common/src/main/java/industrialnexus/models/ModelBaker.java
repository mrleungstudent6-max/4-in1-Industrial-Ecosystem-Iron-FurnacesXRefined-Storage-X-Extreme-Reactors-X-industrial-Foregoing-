package industrialnexus.models;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/** Bakes models, also later and from several threads, and keeps the results. */
public final class ModelBaker {
    /** What to bake; equal keys share one result. */
    public interface SharedOperationKey<T> {
        T compute(ModelBaker baker);
    }

    private final net.minecraft.client.resources.model.ModelBaker baker;
    private final Map<SharedOperationKey<?>, Object> results = new ConcurrentHashMap<>();

    private final Function<Material, TextureAtlasSprite> sprites;

    private ModelBaker(net.minecraft.client.resources.model.ModelBaker baker, Function<Material, TextureAtlasSprite> sprites) {
        this.baker = baker;
        this.sprites = sprites;
    }

    public static ModelBaker of(net.minecraft.client.resources.model.ModelBaker baker, Function<Material, TextureAtlasSprite> sprites) {
        return new ModelBaker(baker, sprites);
    }

    @SuppressWarnings("unchecked")
    public <T> T compute(SharedOperationKey<T> key) {
        Object known = results.get(key);
        if (known != null) return (T) known;
        // Not computeIfAbsent: one key may ask for another.
        T made = key.compute(this);
        Object other = results.putIfAbsent(key, made);
        return other == null ? made : (T) other;
    }

    /** The game keeps baked models in a map that is not made for several threads, and block models of all blocks share it. */
    public BakedModel bake(ResourceLocation id, ModelState state) {
        synchronized (ModelBaker.class) {
            return baker.bake(id, state);
        }
    }

    public Sprites sprites() {
        return new Sprites(sprites);
    }

    public ResolvedModel getModel(ResourceLocation id) {
        return new ResolvedModel(id);
    }

    public record Sprites(Function<Material, TextureAtlasSprite> sprites) {
        public TextureAtlasSprite get(Material material) {
            return sprites.apply(material);
        }
    }
}
