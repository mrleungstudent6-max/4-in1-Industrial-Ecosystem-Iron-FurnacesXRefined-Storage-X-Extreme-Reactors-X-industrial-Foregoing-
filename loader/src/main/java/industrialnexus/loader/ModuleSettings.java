package industrialnexus.loader;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;

/**
 * The player's on/off switches. Read before mods load, so this cannot use NeoForge's config system.
 */
final class ModuleSettings {
    private final Path file;
    private final Properties stored = new Properties();
    private final Map<String, Boolean> seen = new TreeMap<>();

    private ModuleSettings(Path file) {
        this.file = file;
    }

    static ModuleSettings load(Path file) throws IOException {
        ModuleSettings settings = new ModuleSettings(file);
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                settings.stored.load(reader);
            }
        }
        return settings;
    }

    boolean isEnabled(String moduleId) {
        boolean enabled = !"false".equalsIgnoreCase(stored.getProperty(moduleId, "true").trim());
        seen.put(moduleId, enabled);
        return enabled;
    }

    /**
     * Writes the file when a switch is missing from it, and otherwise leaves the player's file alone.
     */
    void save() throws IOException {
        if (stored.stringPropertyNames().containsAll(seen.keySet())) {
            return;
        }
        StringBuilder text = new StringBuilder("""
                # Industrial Nexus modules. Set one to false to turn it off, then restart the game.
                # Turning a module off removes its blocks and items from existing worlds.
                # Use the same settings on the server and on every client.
                """);
        seen.forEach((id, enabled) -> text.append(id).append('=').append(enabled).append('\n'));
        Files.createDirectories(file.getParent());
        Files.writeString(file, text);
    }
}
