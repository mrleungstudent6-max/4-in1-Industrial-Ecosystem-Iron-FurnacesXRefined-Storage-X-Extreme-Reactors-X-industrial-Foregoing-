package industrialnexus.neo.mixin;

import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.entity.player.ItemEntityPickupEvent;
import industrialnexus.neo.neoforge.common.util.TriState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntity.class)
public abstract class ItemEntityMixin {
    @Shadow
    private int pickupDelay;

    @Inject(method = "playerTouch", at = @At("HEAD"), cancellable = true)
    private void nexus$pickup(Player player, CallbackInfo info) {
        if (player.level().isClientSide()) return;
        TriState result = NeoForge.EVENT_BUS.post(new ItemEntityPickupEvent.Pre(player, (ItemEntity) (Object) this)).canPickup();
        if (result == TriState.FALSE) info.cancel();
        else if (result == TriState.TRUE) pickupDelay = 0;
    }
}
