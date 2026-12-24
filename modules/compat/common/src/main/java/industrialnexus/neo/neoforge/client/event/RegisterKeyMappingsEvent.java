package industrialnexus.neo.neoforge.client.event;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import net.minecraft.client.KeyMapping;

import java.util.function.Consumer;

public class RegisterKeyMappingsEvent extends Event implements IModBusEvent {
    private final Consumer<KeyMapping> output;

    public RegisterKeyMappingsEvent(Consumer<KeyMapping> output) { this.output = output; }

    public void register(KeyMapping key) { output.accept(key); }

    /** Custom categories are made with {@link KeyMapping.Category#register}, which already lists them. */
    public void registerCategory(KeyMapping.Category category) {}
}
