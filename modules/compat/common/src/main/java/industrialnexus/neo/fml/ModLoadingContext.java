package industrialnexus.neo.fml;

/** Knows which mod is being made right now. */
public final class ModLoadingContext {
    private static final ModLoadingContext INSTANCE = new ModLoadingContext();
    private ModContainer active;

    private ModLoadingContext() {}

    public static ModLoadingContext get() { return INSTANCE; }

    public ModContainer getActiveContainer() {
        if (active == null) throw new IllegalStateException("No mod is being loaded");
        return active;
    }

    @org.jetbrains.annotations.Nullable ModContainer active() { return active; }

    public void setActiveContainer(ModContainer container) { active = container; }

    public String getActiveNamespace() { return active == null ? "minecraft" : active.getNamespace(); }
}
