package industrialnexus.oldest.of;

import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class BlockApiLookup_ {
    private BlockApiLookup_() {}

    /** Fabric API refuses to look for items in the world of the client; what the game itself knows there is enough to see if something fits. */
    public static @Nullable Object find(BlockApiLookup lookup, Level level, BlockPos pos, @Nullable BlockState state, @Nullable BlockEntity entity, @Nullable Object context) {
        if (lookup != ItemStorage.SIDED || !level.isClientSide()) return lookup.find(level, pos, state, entity, context);
        BlockEntity there = entity == null ? level.getBlockEntity(pos) : entity;
        return there instanceof Container container ? InventoryStorage.of(container, (Direction) context) : null;
    }
}
