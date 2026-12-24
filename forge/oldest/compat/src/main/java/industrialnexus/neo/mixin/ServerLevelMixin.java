package industrialnexus.neo.mixin;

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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin extends Level implements CapabilityHooks.Listening {
    @Unique
    private CapabilityListenerHolder nexus$listeners;

    private ServerLevelMixin() { super(null, null, null, null, false, false, 0); }

    @Override
    public CapabilityListenerHolder nexus$listeners() {
        if (nexus$listeners == null) nexus$listeners = new CapabilityListenerHolder();
        return nexus$listeners;
    }

    // Only the general class has these two in this version.
    @Override
    public void updateNeighborsAt(BlockPos pos, Block source) {
        nexus$post(pos, EnumSet.allOf(Direction.class));
        super.updateNeighborsAt(pos, source);
    }

    @Override
    public void updateNeighborsAtExceptFromFacing(BlockPos pos, Block source, Direction skipped) {
        nexus$post(pos, EnumSet.complementOf(EnumSet.of(skipped)));
        super.updateNeighborsAtExceptFromFacing(pos, source, skipped);
    }

    @Unique
    private void nexus$post(BlockPos pos, EnumSet<Direction> sides) {
        ServerLevel self = (ServerLevel) (Object) this;
        NeoForge.EVENT_BUS.post(new BlockEvent.NeighborNotifyEvent(self, pos, self.getBlockState(pos), sides));
    }

    @Inject(method = "tickNonPassenger", at = @At("HEAD"), cancellable = true)
    private void nexus$tick(Entity entity, CallbackInfo info) { if (NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(entity)).isCanceled()) info.cancel(); }
}
