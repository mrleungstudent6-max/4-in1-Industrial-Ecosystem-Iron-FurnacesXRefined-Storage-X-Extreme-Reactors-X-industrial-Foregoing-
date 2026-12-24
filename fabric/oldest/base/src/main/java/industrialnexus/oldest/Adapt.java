package industrialnexus.oldest;

import io.netty.util.concurrent.GenericFutureListener;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Parameters that the methods in rules-1.18.2.txt have only in one of the versions. */
public final class Adapt {
    private Adapt() {}

    public static @Nullable GenericFutureListener noListener() { return null; }

    public static @Nullable PacketSendListener none() { return null; }

    public static @Nullable ServerLevel server(Level level) { return level instanceof ServerLevel server ? server : null; }
}
