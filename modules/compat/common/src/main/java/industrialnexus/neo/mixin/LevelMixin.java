package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import industrialnexus.neo.ext.FreshBlockEntities;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin implements FreshBlockEntities {
    @Unique
    private List<BlockEntity> nexus$fresh = new ArrayList<>();

    @Override
    public void nexus$add(Collection<BlockEntity> entities) { nexus$fresh.addAll(entities); }

    /** Block entities learn that they are in the level before the first tick of the block entities after they were added. */
    @Inject(method = "tickBlockEntities", at = @At("HEAD"))
    private void nexus$load(CallbackInfo info) {
        if (nexus$fresh.isEmpty()) return;
        List<BlockEntity> fresh = nexus$fresh;
        nexus$fresh = new ArrayList<>();
        for (BlockEntity entity : fresh) if (!entity.isRemoved() && entity.hasLevel()) entity.onLoad();
    }

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;updatePOIOnBlockStateChange(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)V", shift = At.Shift.AFTER))
    private void nexus$changed(BlockPos pos, BlockState state, int flags, int limit, CallbackInfoReturnable<Boolean> info, @Local(name = "oldState") BlockState oldState) {
        state.getBlock().onBlockStateChange((Level) (Object) this, pos, oldState, state);
    }

    /** Abilities may depend on the state of a block. */
    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At(value = "INVOKE_ASSIGN",
            target = "Lnet/minecraft/world/level/chunk/LevelChunk;setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Lnet/minecraft/world/level/block/state/BlockState;"))
    private void nexus$invalidate(BlockPos pos, BlockState state, int flags, int limit, CallbackInfoReturnable<Boolean> info) { ((Level) (Object) this).invalidateCapabilities(pos); }
}
