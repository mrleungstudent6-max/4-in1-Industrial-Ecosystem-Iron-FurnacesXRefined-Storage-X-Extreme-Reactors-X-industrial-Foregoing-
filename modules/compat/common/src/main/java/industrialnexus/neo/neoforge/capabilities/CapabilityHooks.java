package industrialnexus.neo.neoforge.capabilities;

import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.transfer.item.VanillaContainerWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;

public final class CapabilityHooks {
    static boolean initFinished;

    private CapabilityHooks() {}

    public static void init() {
        ModLoader.post(new RegisterCapabilitiesEvent());
        initFinished = true;
    }

    /** The holders of what a level must tell when an ability changes. */
    public interface Listening {
        CapabilityListenerHolder nexus$listeners();
    }

    public static void invalidate(Level level, BlockPos pos) { if (level instanceof Listening l) l.nexus$listeners().invalidatePos(pos); }

    public static void invalidate(Level level, ChunkAccess chunk) { if (level instanceof Listening l) l.nexus$listeners().invalidateChunk(chunk.getPos()); }
}
