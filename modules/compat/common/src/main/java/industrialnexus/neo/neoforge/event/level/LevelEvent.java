package industrialnexus.neo.neoforge.event.level;

import industrialnexus.neo.bus.api.Event;
import net.minecraft.world.level.LevelAccessor;

public abstract class LevelEvent extends Event {
    private final LevelAccessor level;

    protected LevelEvent(LevelAccessor level) { this.level = level; }

    public LevelAccessor getLevel() { return level; }

    public static class Unload extends LevelEvent {
        public Unload(LevelAccessor level) { super(level); }
    }
}
