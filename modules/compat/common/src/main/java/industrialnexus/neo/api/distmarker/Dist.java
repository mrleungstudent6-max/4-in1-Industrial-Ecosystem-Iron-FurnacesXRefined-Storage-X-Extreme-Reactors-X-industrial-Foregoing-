package industrialnexus.neo.api.distmarker;

public enum Dist {
    CLIENT, DEDICATED_SERVER;

    public boolean isClient() { return this == CLIENT; }

    public boolean isDedicatedServer() { return !isClient(); }
}
