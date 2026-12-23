package industrialnexus.back.of;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class BucketPickup_ {
    private BucketPickup_() {}

    public static ItemStack pickupBlock(BucketPickup block, @Nullable Player player, LevelAccessor level, BlockPos pos, BlockState state) { return block.pickupBlock(level, pos, state); }
}
