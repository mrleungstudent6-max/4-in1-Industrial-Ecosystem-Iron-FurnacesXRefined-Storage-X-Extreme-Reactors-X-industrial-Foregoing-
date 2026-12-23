package industrialnexus.back;

/** The speed of the game cannot be changed here. */
public final class TickRateManager {
    public static final TickRateManager INSTANCE = new TickRateManager();

    private TickRateManager() {}

    public boolean runsNormally() { return true; }
}
