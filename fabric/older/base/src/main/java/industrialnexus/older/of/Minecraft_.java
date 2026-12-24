package industrialnexus.older.of;

import net.minecraft.client.Minecraft;

public final class Minecraft_ {
    private Minecraft_() {}

    public static int getFps(Minecraft game) { return Integer.parseInt(game.fpsString.split(" ")[0]); }

    public static long getFrameTimeNs(Minecraft game) { return 1_000_000_000L / Math.max(1, getFps(game)); }
}
