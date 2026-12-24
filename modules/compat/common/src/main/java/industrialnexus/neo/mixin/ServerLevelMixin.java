package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import industrialnexus.neo.neoforge.capabilities.CapabilityListenerHolder;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.level.BlockEvent;
import industrialnexus.neo.neoforge.event.tick.EntityTickEvent;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin implements CapabilityHooks.Listening {
    @Unique
    private CapabilityListenerHolder nexus$listeners;

    @Override
    public CapabilityListenerHolder nexus$listeners() {
        if (nexus$listeners == null) nexus$listeners = new CapabilityListenerHolder();
        return nexus$listeners;
    }

    @Inject(method = "updateNeighborsAt(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;Lnet/minecraft/world/level/redstone/Orientation;)V", at = @At("HEAD"))
    private void nexus$notify(BlockPos pos, Block source, @Nullable Orientation orientation, CallbackInfo info) { nexus$post(pos, EnumSet.allOf(Direction.class)); }

    @Inject(method = "updateNeighborsAtExceptFromFacing", at = @At("HEAD"))
    private void nexus$notifyExcept(BlockPos pos, Block source, Direction skipped, @Nullable Orientation orientation, CallbackInfo info) { nexus$post(pos, EnumSet.complementOf(EnumSet.of(skipped))); }

    @Unique
    private void nexus$post(BlockPos pos, EnumSet<Direction> sides) {
        ServerLevel self = (ServerLevel) (Object) this;
        NeoForge.EVENT_BUS.post(new BlockEvent.NeighborNotifyEvent(self, pos, self.getBlockState(pos), sides));
    }

    @WrapMethod(method = "tickNonPassenger")
    private void nexus$tick(Entity entity, Operation<Void> original) {
        if (!NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity)).isCanceled()) original.call(entity);
    }
}
