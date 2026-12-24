package industrialnexus.neo.neoforge.event.level;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.bus.api.ICancellableEvent;
import industrialnexus.neo.bus.api.ICancellableEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;

public abstract class BlockEvent extends Event {
    private final LevelAccessor level;
    private final BlockPos pos;
    private final BlockState state;

    protected BlockEvent(LevelAccessor level, BlockPos pos, BlockState state) {
        this.level = level;
        this.pos = pos;
        this.state = state;
    }

    public LevelAccessor getLevel() { return level; }

    public BlockPos getPos() { return pos; }

    public BlockState getState() { return state; }

    /** A block tells the blocks around it that it changed. */
    public static class NeighborNotifyEvent extends BlockEvent {
        private final EnumSet<Direction> sides;

        public NeighborNotifyEvent(LevelAccessor level, BlockPos pos, BlockState state, EnumSet<Direction> sides) {
            super(level, pos, state);
            this.sides = sides;
        }

        public EnumSet<Direction> getNotifiedSides() { return sides; }
    }

    /** A player is about to break a block. */
    public static class BreakEvent extends BlockEvent implements ICancellableEvent {
        private final Player player;

        public BreakEvent(LevelAccessor level, BlockPos pos, BlockState state, Player player) {
            super(level, pos, state);
            this.player = player;
        }

        public Player getPlayer() { return player; }
    }
}
