package industrialnexus.back;

/** What the layer for Forge has to start here. */
public final class BackMain {
    private BackMain() {}

    public static void init() { Components.init(); }

    /** When the registries of the game are open. */
    public static void register() { CopyName.init(); }
}
