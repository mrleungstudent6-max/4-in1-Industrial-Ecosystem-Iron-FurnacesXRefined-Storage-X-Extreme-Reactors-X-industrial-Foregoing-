package industrialnexus.older;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.resources.model.UnbakedModel;

public final class ModelLoadingPlugin$Context {
    private final Event<ModelResolver> models = EventFactory.createArrayBacked(ModelResolver.class, all -> context -> {
        for (ModelResolver one : all) {
            UnbakedModel model = one.resolveModel(context);
            if (model != null) return model;
        }
        return null;
    });

    public Event<ModelResolver> resolveModel() { return models; }
}
