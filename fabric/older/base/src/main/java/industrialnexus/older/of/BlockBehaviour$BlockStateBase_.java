package industrialnexus.older.of;

import net.minecraft.world.level.block.state.BlockBehaviour;

public final class BlockBehaviour$BlockStateBase_ {
    private BlockBehaviour$BlockStateBase_() {}

    public static boolean isSolid(BlockBehaviour.BlockStateBase state) { return state.getMaterial().isSolid(); }

    public static boolean liquid(BlockBehaviour.BlockStateBase state) { return state.getMaterial().isLiquid(); }
}
