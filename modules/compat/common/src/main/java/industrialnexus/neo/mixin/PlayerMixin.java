package industrialnexus.neo.mixin;

import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.tick.PlayerTickEvent;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void nexus$tick(CallbackInfo info) { NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post((Player) (Object) this)); }
}
