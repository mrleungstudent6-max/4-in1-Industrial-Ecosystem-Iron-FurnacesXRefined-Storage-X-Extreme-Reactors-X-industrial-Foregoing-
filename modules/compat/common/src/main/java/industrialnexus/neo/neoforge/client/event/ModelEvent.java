package industrialnexus.neo.neoforge.client.event;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import net.minecraft.client.resources.model.ModelBakery;


public abstract class ModelEvent extends Event implements IModBusEvent {
    /** The baked models may be replaced here. */
    public static class ModifyBakingResult extends ModelEvent {
        private final ModelBakery.BakingResult result;

        public ModifyBakingResult(ModelBakery.BakingResult result) { this.result = result; }

        public ModelBakery.BakingResult getBakingResult() { return result; }
    }

    /** Adds models that belong to no block or item. */
    public static class RegisterAdditional extends ModelEvent {
        private final java.util.function.Consumer<net.minecraft.resources.ResourceLocation> models;

        public RegisterAdditional(java.util.function.Consumer<net.minecraft.resources.ResourceLocation> models) { this.models = models; }

        public void register(net.minecraft.resources.ResourceLocation id) { models.accept(id); }
    }
}
