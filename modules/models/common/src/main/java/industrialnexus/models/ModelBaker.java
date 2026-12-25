package industrialnexus.models;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Bakes models, also later and from several threads, and keeps the results. */
public final class ModelBaker {
    /** What to bake; equal keys share one result. */
    public interface SharedOperationKey<T> {
        T compute(ModelBaker baker);
    }

    private final net.minecraft.client.resources.model.ModelBaker baker;
    private final Map<SharedOperationKey<?>, Object> results = new ConcurrentHashMap<>();

    private ModelBaker(net.minecraft.client.resources.model.ModelBaker baker) {
        this.baker = baker;
    }

    public static ModelBaker of(net.minecraft.client.resources.model.ModelBaker baker) {
        return new ModelBaker(baker);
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
        return new Sprites(baker);
    }

    public ResolvedModel getModel(ResourceLocation id) {
        return new ResolvedModel(id);
    }

    public record Sprites(net.minecraft.client.resources.model.ModelBaker baker) {
        public TextureAtlasSprite get(Material material, ModelDebugName name) {
            return baker.sprites().get(material);
        }
    }
}
