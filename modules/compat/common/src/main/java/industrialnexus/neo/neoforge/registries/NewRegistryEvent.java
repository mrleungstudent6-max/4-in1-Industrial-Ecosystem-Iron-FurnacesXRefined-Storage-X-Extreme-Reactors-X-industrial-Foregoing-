package industrialnexus.neo.neoforge.registries;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import net.minecraft.core.Registry;

import java.util.ArrayList;
import java.util.List;

public class NewRegistryEvent extends Event implements IModBusEvent {
    private final List<Registry<?>> created = new ArrayList<>();

    public <T> Registry<T> create(RegistryBuilder<T> builder) {
        Registry<T> registry = builder.create();
        created.add(registry);
        return registry;
    }

    public <T> void register(Registry<T> registry) { created.add(registry); }

    public List<Registry<?>> created() { return created; }
}
