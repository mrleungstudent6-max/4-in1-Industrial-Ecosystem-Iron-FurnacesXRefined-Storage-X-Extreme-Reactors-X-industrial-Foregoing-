package industrialnexus.back.of;

import industrialnexus.back.DeltaTracker;
import net.minecraft.client.Minecraft;

public final class Minecraft_ {
    private Minecraft_() {}

    public static DeltaTracker getTimer(Minecraft client) { return DeltaTracker.INSTANCE; }
}
