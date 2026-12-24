package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import industrialnexus.neo.ext.BlockHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @WrapOperation(method = "destroyBlock", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean nexus$remove(Level level, BlockPos pos, BlockState replacement, int flags, Operation<Boolean> original) {
        BlockState state = level.getBlockState(pos);
        if (!BlockHooks.REMOVAL.in(state.getBlock())) return original.call(level, pos, replacement, flags);
        return state.getBlock().onDestroyedByPlayer(state, level, pos, minecraft.player, minecraft.player.getMainHandItem().copy(), false, level.getFluidState(pos));
    }
}
