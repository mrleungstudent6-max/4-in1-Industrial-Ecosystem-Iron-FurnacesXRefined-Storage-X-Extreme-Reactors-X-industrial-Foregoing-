package industrialnexus.neo.neoforge.client.renderstate;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import java.util.function.BiConsumer;
import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;

import java.util.List;

/** Only for players and what looks like them: nothing of ours needs another entity. */
public class RegisterRenderStateModifiersEvent extends Event implements IModBusEvent {
    private final List<BiConsumer<AbstractClientPlayer, PlayerRenderState>> avatars;

    public RegisterRenderStateModifiersEvent(List<BiConsumer<AbstractClientPlayer, PlayerRenderState>> avatars) { this.avatars = avatars; }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public void registerEntityModifier(Class renderer, BiConsumer modifier) {
        if (renderer != PlayerRenderer.class) throw new IllegalArgumentException("Not supported: " + renderer);
        avatars.add(modifier);
    }
}
