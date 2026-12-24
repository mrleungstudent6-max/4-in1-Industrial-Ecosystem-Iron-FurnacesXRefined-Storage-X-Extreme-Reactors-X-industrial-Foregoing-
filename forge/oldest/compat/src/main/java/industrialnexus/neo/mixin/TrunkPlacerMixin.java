package industrialnexus.neo.mixin;

import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import java.util.Random;
import industrialnexus.neo.ext.IBlockExt;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TrunkPlacer.class)
public abstract class TrunkPlacerMixin {
    @Inject(method = "setDirtAt", at = @At("HEAD"), cancellable = true)
    private static void nexus$grow(LevelSimulatedReader reader, BiConsumer<BlockPos, BlockState> setter, Random random, BlockPos pos, TreeConfiguration tree, CallbackInfo info) {
        if (!(reader instanceof net.minecraft.world.level.LevelReader level)) return;
        BlockState state = level.getBlockState(pos);
        if (((IBlockExt) state.getBlock()).onTreeGrow(state, level, setter, random, pos, tree)) info.cancel();
    }
}
