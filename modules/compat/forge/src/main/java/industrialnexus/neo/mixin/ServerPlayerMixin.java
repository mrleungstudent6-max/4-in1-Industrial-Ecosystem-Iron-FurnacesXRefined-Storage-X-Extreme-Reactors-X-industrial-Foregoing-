package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.IEntityExt;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.common.extensions.DataMenuType;
import industrialnexus.neo.neoforge.common.extensions.MenuDataPayload;
import industrialnexus.neo.neoforge.event.entity.living.LivingDeathEvent;
import industrialnexus.neo.neoforge.network.PacketDistributor;
import java.util.OptionalInt;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void nexus$copy(ServerPlayer old, boolean alive, CallbackInfo info) { ((IEntityExt) this).nexus$data().copyFrom(((IEntityExt) old).nexus$data(), !alive); }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void nexus$die(DamageSource source, CallbackInfo info) {
        if (NeoForge.EVENT_BUS.post(new LivingDeathEvent((ServerPlayer) (Object) this, source)).isCanceled()) info.cancel();
    }

    /** Menus of the bundled mods may need data on the client. */
    @Inject(method = "openMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/network/ServerGamePacketListenerImpl;send(Lnet/minecraft/network/protocol/Packet;)V"), locals = org.spongepowered.asm.mixin.injection.callback.LocalCapture.CAPTURE_FAILHARD)
    private void nexus$menuData(MenuProvider provider, CallbackInfoReturnable<OptionalInt> info, AbstractContainerMenu menu) {
        if (menu.getType() instanceof DataMenuType<?>) PacketDistributor.sendToPlayer((ServerPlayer) (Object) this, MenuDataPayload.of((ServerPlayer) (Object) this, provider, menu));
    }
}
