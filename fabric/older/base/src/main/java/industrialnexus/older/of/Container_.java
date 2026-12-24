package industrialnexus.older.of;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class Container_ {
    private Container_() {}

    public static boolean stillValidBlockEntity(BlockEntity entity, Player player) {
        var pos = entity.getBlockPos();
        return entity.getLevel() != null && entity.getLevel().getBlockEntity(pos) == entity && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
    }
}
