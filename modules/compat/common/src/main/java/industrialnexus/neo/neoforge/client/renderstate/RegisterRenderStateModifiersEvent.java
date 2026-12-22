package industrialnexus.neo.neoforge.client.renderstate;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;

import java.util.List;

public class RegisterRenderStateModifiersEvent extends Event implements IModBusEvent {
    private final List<AvatarRenderStateModifier> avatars;

    public RegisterRenderStateModifiersEvent(List<AvatarRenderStateModifier> avatars) { this.avatars = avatars; }

    public void registerAvatarEntityModifier(AvatarRenderStateModifier modifier) { avatars.add(modifier); }
}
