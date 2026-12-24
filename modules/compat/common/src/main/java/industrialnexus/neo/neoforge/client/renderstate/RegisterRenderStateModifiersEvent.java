package industrialnexus.neo.neoforge.client.renderstate;

import net.minecraft.world.entity.Avatar;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import java.util.function.BiConsumer;
import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;

import java.util.List;

/** Only for players and what looks like them: nothing of ours needs another entity. */
public class RegisterRenderStateModifiersEvent extends Event implements IModBusEvent {
    private final List<BiConsumer<Avatar, AvatarRenderState>> avatars;

    public RegisterRenderStateModifiersEvent(List<BiConsumer<Avatar, AvatarRenderState>> avatars) { this.avatars = avatars; }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public void registerEntityModifier(Class renderer, BiConsumer modifier) {
        if (renderer != AvatarRenderer.class) throw new IllegalArgumentException("Not supported: " + renderer);
        avatars.add(modifier);
    }
}
