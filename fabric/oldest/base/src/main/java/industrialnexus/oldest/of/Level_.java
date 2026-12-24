package industrialnexus.oldest.of;

import industrialnexus.oldest.GameEvent$Context;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

public final class Level_ {
    private Level_() {}

    public static void gameEvent(Level level, GameEvent event, BlockPos pos, GameEvent$Context context) { level.gameEvent(context.sourceEntity(), event, pos); }
}
