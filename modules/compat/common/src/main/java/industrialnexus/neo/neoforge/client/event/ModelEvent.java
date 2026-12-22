package industrialnexus.neo.neoforge.client.event;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import industrialnexus.neo.neoforge.client.model.standalone.UnbakedStandaloneModel;
import net.minecraft.client.resources.model.ModelBakery;

import java.util.Map;

public abstract class ModelEvent extends Event implements IModBusEvent {
    /** The baked models may be replaced here. */
    public static class ModifyBakingResult extends ModelEvent {
        private final ModelBakery.BakingResult result;

        public ModifyBakingResult(ModelBakery.BakingResult result) { this.result = result; }

        public ModelBakery.BakingResult getBakingResult() { return result; }
    }

    /** Adds models that belong to no block or item. */
    public static class RegisterStandalone extends ModelEvent {
        private final Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> models;

        public RegisterStandalone(Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> models) { this.models = models; }

        public <T> void register(StandaloneModelKey<T> key, UnbakedStandaloneModel<T> model) { models.put(key, model); }
    }
}
