package industrialnexus.back.of;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import org.jetbrains.annotations.Nullable;

public final class LiquidBlockContainer_ {
    private LiquidBlockContainer_() {}

    public static boolean canPlaceLiquid(LiquidBlockContainer block, @Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) { return block.canPlaceLiquid(level, pos, state, fluid); }
}
