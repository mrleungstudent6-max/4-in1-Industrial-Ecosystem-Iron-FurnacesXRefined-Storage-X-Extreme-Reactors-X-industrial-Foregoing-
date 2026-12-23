package industrialnexus.neo.neoforge.client.event;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;

public abstract class ModelEvent extends Event implements IModBusEvent {
    /** Adds models that belong to no block or item. */
    public static class RegisterAdditional extends ModelEvent {
        private final Set<ModelResourceLocation> models;
        public RegisterAdditional(Set<ModelResourceLocation> models) { this.models = models; }
        public void register(ModelResourceLocation model) { models.add(model); }
    }

    /** The baked models may be replaced here. */
    public static class ModifyBakingResult extends ModelEvent {
        private final Map<ModelResourceLocation, BakedModel> models;
        public ModifyBakingResult(Map<ModelResourceLocation, BakedModel> models) { this.models = models; }
        public Map<ModelResourceLocation, BakedModel> getModels() { return models; }
    }

    /** All models are ready. */
    public static class BakingCompleted extends ModelEvent {
        private final ModelManager manager;
        private final ModelBakery bakery;
        private final Map<ModelResourceLocation, BakedModel> models;
        public BakingCompleted(ModelManager manager, Map<ModelResourceLocation, BakedModel> models, ModelBakery bakery) {
            this.bakery = bakery;
            this.manager = manager;
            this.models = models;
        }
        public ModelBakery getModelBakery() { return bakery; }
        public ModelManager getModelManager() { return manager; }
        public Map<ModelResourceLocation, BakedModel> getModels() { return models; }
    }

    /** Lets mods load models that are not made of vanilla's elements. */
    public static class RegisterGeometryLoaders extends ModelEvent {
        private final Map<net.minecraft.resources.ResourceLocation, net.minecraftforge.client.model.geometry.IGeometryLoader<?>> loaders;

        public RegisterGeometryLoaders(Map<net.minecraft.resources.ResourceLocation, net.minecraftforge.client.model.geometry.IGeometryLoader<?>> loaders) { this.loaders = loaders; }

        public void register(net.minecraft.resources.ResourceLocation id, net.minecraftforge.client.model.geometry.IGeometryLoader<?> loader) { loaders.put(id, loader); }
    }
}
