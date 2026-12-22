package industrialnexus.neo.neoforge.network.event;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import industrialnexus.neo.neoforge.network.registration.PayloadRegistrar;

public class RegisterPayloadHandlersEvent extends Event implements IModBusEvent {
    public PayloadRegistrar registrar(String version) { return new PayloadRegistrar(); }
}
