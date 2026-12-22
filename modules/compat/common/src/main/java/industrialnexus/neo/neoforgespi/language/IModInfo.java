package industrialnexus.neo.neoforgespi.language;

public interface IModInfo {
    String getModId();

    String getDisplayName();

    ModVersion getVersion();

    /** Only what the bundled mods need from the version of a mod. */
    record ModVersion(String text) {
        @Override
        public String toString() { return text; }
    }

    ModConfig getConfig();

    record ModConfig(String authors) {
        public java.util.Optional<Object> getConfigElement(String key) { return key.equals("authors") ? java.util.Optional.of(authors) : java.util.Optional.empty(); }
    }
}
