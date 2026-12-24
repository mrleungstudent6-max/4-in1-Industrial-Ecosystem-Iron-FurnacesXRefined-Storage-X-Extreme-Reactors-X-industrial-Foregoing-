package industrialnexus.oldest;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public record GameEvent$Context(@Nullable Entity sourceEntity, @Nullable BlockState affectedState) {
    public static GameEvent$Context of(@Nullable Entity entity) { return new GameEvent$Context(entity, null); }

    public static GameEvent$Context of(@Nullable BlockState state) { return new GameEvent$Context(null, state); }

    public static GameEvent$Context of(@Nullable Entity entity, @Nullable BlockState state) { return new GameEvent$Context(entity, state); }
}
