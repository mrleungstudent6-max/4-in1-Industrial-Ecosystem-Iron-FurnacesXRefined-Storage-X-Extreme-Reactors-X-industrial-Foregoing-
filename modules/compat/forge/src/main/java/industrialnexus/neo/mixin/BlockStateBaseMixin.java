package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.BlockHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import industrialnexus.neo.neoforge.common.util.TriState;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class BlockStateBaseMixin {
    @Inject(method = "canSurvive", at = @At("HEAD"), cancellable = true)
    private void nexus$sustain(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        BlockState self = (BlockState) (Object) this;
        Block block = self.getBlock();
        if (!(block instanceof BushBlock || block instanceof CactusBlock || block instanceof SugarCaneBlock || block instanceof BambooStalkBlock || block instanceof BambooSaplingBlock)) return;
        BlockPos below = pos.below();
        BlockState soil = level.getBlockState(below);
        if (!BlockHooks.SOIL.in(soil.getBlock())) return;
        TriState decision = soil.getBlock().canSustainPlant(soil, level, below, Direction.UP, self);
        if (decision != TriState.DEFAULT) info.setReturnValue(decision == TriState.TRUE);
    }
}
