package industrialnexus.older.of;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;

public final class BonemealableBlock_ {
    private BonemealableBlock_() {}

    public static boolean isValidBonemealTarget(BonemealableBlock block, LevelReader level, BlockPos pos, BlockState state, boolean client) { return block.isValidBonemealTarget(level, pos, state, client); }
}
