package industrialnexus.models.mixin;

import industrialnexus.storage.RemovalAware;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    @Inject(method = "onRemove", at = @At("HEAD"))
    private void nexus$removed(Level level, BlockPos pos, BlockState next, boolean moved, CallbackInfo info) {
        BlockState state = (BlockState) (Object) this;
        if (!RemovalAware.QUIET.get() && state.hasBlockEntity() && !state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof RemovalAware entity) entity.preRemoveSideEffects(pos, state);
    }
}
