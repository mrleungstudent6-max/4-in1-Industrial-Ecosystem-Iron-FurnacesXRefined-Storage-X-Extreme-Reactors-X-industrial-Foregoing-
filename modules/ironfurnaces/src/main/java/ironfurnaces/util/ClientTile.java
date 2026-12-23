// Written for Industrial Nexus (2026-12): not part of the original Iron Furnaces.
package ironfurnaces.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Finds the block entity a menu belongs to. */
public final class ClientTile {
    private ClientTile() {
    }

    /**
     * A client can be told to open a menu of a block it does not have (yet, or any more). It then gets a block entity of
     * the same kind that is not in the world: the server sends everything the screen shows. Menu and block share their name.
     */
    public static BlockEntity get(Level level, BlockPos pos, MenuType<?> type) {
        BlockEntity found = level.getBlockEntity(pos);
        if (!level.isClientSide()) {
            return found;
        }
        Block block = BuiltInRegistries.BLOCK.getValue(BuiltInRegistries.MENU.getKey(type));
        if (found != null && found.getBlockState().is(block) || !(block instanceof EntityBlock maker)) {
            return found;
        }
        BlockEntity stand = maker.newBlockEntity(pos, block.defaultBlockState());
        stand.setLevel(level);
        return stand;
    }
}
