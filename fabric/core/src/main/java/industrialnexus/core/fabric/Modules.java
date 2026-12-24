package industrialnexus.core.fabric;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeMap;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The modules and the player's switches for them.
 * <p>
 * Fabric cannot leave out a mod that is inside another one, so a module that is switched off is still in the list of mods,
 * but its entrypoints, mixins, recipes and assets are not used: see {@link ModuleAdapter}, {@link ModuleMixins} and
 * {@link industrialnexus.core.fabric.mixin.ModNioPackResourcesMixin}.
 */
public final class Modules {
    private static final Logger LOGGER = LoggerFactory.getLogger("Industrial Nexus");
    /** A bundled mod says with this that it is a part of the bundle. The same mod from its own authors does not have it and is left alone. */
    private static final String MARKER = "industrialnexus:module";
    static final Map<String, String> SWITCHES = new LinkedHashMap<>();
    /** Libraries and the only module that uses them. */
    private static final Map<String, String> LIBRARIES = Map.of("titanium", "industrialforegoing");
    private static final Set<String> OFF = new HashSet<>();

    static {
        SWITCHES.put("ironfurnaces", "Iron Furnaces");
        SWITCHES.put("refinedstorage", "Refined Storage 2");
        SWITCHES.put("industrialforegoing", "Industrial Foregoing");
        SWITCHES.put("bigreactors", "Extreme Reactors 2 (unofficial rewrite)");
        load(FabricLoader.getInstance().getConfigDir().resolve("industrialnexus-modules.properties"));
        FabricLoader.getInstance().getObjectShare().put("industrialnexus:disabled", Set.copyOf(OFF));
    }

    private Modules() {}

    /** Whether a mod is a part of the bundle that is switched off. */
    public static boolean isOff(String modId) { return OFF.contains(modId); }

    private static boolean isBundled(ModContainer mod) { return mod.getMetadata().containsCustomValue(MARKER); }

    private static void load(Path file) {
        Properties stored = new Properties();
        if (Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                stored.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                LOGGER.error("[Industrial Nexus] Could not read {}; every module is on", file, e);
            }
        }
        Map<String, Boolean> seen = new TreeMap<>();
        SWITCHES.forEach((id, name) -> {
            boolean on = !"false".equalsIgnoreCase(stored.getProperty(id, "true").trim());
            seen.put(id, on);
            var mod = FabricLoader.getInstance().getModContainer(id);
            if (mod.isEmpty()) LOGGER.info("[Industrial Nexus] {}: not included.", name);
            else if (!isBundled(mod.get())) LOGGER.info("[Industrial Nexus] {}: the separately installed version {} is used instead.", name, mod.get().getMetadata().getVersion().getFriendlyString());
            else if (on) LOGGER.info("[Industrial Nexus] {}: enabled.", name);
            else {
                OFF.add(id);
                LOGGER.info("[Industrial Nexus] {}: disabled in config/industrialnexus-modules.properties.", name);
            }
        });
        LIBRARIES.forEach((library, user) -> {
            if (OFF.contains(user) && FabricLoader.getInstance().getModContainer(library).filter(Modules::isBundled).isPresent()) OFF.add(library);
        });
        if (stored.stringPropertyNames().containsAll(seen.keySet())) return;
        StringBuilder text = new StringBuilder("""
                # Industrial Nexus modules. Set one to false to turn it off, then restart the game.
                # Turning a module off removes its blocks and items from existing worlds.
                # Use the same settings on the server and on every client.
                """);
        seen.forEach((id, on) -> text.append(id).append('=').append(on).append('\n'));
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, text);
        } catch (IOException e) {
            LOGGER.error("[Industrial Nexus] Could not write {}", file, e);
        }
    }
}
