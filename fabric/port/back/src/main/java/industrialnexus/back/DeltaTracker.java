package industrialnexus.back;

import net.minecraft.client.Minecraft;

public final class DeltaTracker {
    public static final DeltaTracker INSTANCE = new DeltaTracker();

    private DeltaTracker() {}

    public float getGameTimeDeltaPartialTick(boolean always) { return Minecraft.getInstance().isPaused() ? Minecraft.getInstance().pausePartialTick : Minecraft.getInstance().getFrameTime(); }

    public float getGameTimeDeltaTicks() { return Minecraft.getInstance().getDeltaFrameTime(); }
}
