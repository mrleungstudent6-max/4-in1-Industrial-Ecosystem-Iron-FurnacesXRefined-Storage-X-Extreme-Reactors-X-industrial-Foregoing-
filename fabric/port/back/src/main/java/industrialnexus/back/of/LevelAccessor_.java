package industrialnexus.back.of;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

public final class LevelAccessor_ {
    private LevelAccessor_() {}

    public static void gameEvent(LevelAccessor level, @Nullable Entity entity, Holder event, BlockPos pos) { level.gameEvent(entity, (GameEvent) event.value(), pos); }
}
