package industrialnexus.loader;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.moddiscovery.AbstractJarFileModProvider;
import net.minecraftforge.fml.loading.moddiscovery.ModsFolderLocator;
import net.minecraftforge.forgespi.language.IModInfo;
import net.minecraftforge.forgespi.locating.IModLocator;
import net.minecraftforge.forgespi.locating.ModFileLoadingException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

/**
 * Hands the bundled mod jars to Forge, leaving out the ones that cannot or should not run.
 * <p>
 * This happens before Forge scans, verifies or class-loads any of them. A module that is left out therefore
 * contributes nothing at all: no classes, mixins, registrations, recipes or assets.
 */
public final class ForgeModuleLocator extends AbstractJarFileModProvider implements IModLocator {
    private static final Logger LOGGER = LogManager.getLogger("Industrial Nexus");
    private static final String JAR_ROOT = "/META-INF/nexus-modules/";

    @Override
    public String name() { return "industrial nexus modules"; }

    @Override
    public void initArguments(Map<String, ?> arguments) {}

    @Override
    public List<ModFileOrException> scanMods() {
        List<ModFileOrException> found = new ArrayList<>();
        try {
            Map<String, ArtifactVersion> installed = installedMods();
            ModuleSettings settings = ModuleSettings.load(FMLPaths.CONFIGDIR.get().resolve("industrialnexus-modules.properties"));
            found.add(createMod(extract("core.jar")));
            found.add(createMod(extract("compat.jar")));
            for (ModuleDefinition module : ModuleDefinition.readAll(readDefinitions())) {
                ModuleDecision decision = ModuleDecision.decide(module, settings.isEnabled(module.libraryOf() != null ? module.libraryOf() : module.id()), installed);
                LOGGER.info("[Industrial Nexus] {}: {}", module.name(), decision.message());
                if (!decision.load()) continue;
                found.add(createMod(extract(module.jar())));
                if (module.version() != null) installed.put(module.id(), new DefaultArtifactVersion(module.version()));
            }
            settings.save();
        } catch (Exception e) {
            LOGGER.error("[Industrial Nexus] Could not load the bundled modules", e);
            found.add(new ModFileOrException(null, new ModFileLoadingException("Industrial Nexus could not load its modules: " + e)));
        }
        return found;
    }

    /** Forge asks this before it has put its own list together. */
    private static Map<String, ArtifactVersion> installedMods() {
        Map<String, ArtifactVersion> result = new HashMap<>();
        for (ModFileOrException entry : new ModsFolderLocator().scanMods()) {
            if (entry.file() == null || entry.file().getModFileInfo() == null) continue;
            for (IModInfo mod : entry.file().getModFileInfo().getMods()) result.put(mod.getModId(), mod.getVersion());
        }
        return result;
    }

    private static Properties readDefinitions() throws IOException {
        Properties properties = new Properties();
        try (InputStream in = open("/META-INF/nexus-modules.properties")) {
            properties.load(in);
        }
        return properties;
    }

    /** Copies a bundled jar to a directory named after its content, so different versions never overwrite each other. */
    private static Path extract(String name) throws IOException {
        byte[] content;
        try (InputStream in = open(JAR_ROOT + name)) {
            content = in.readAllBytes();
        }
        Path target = FMLPaths.GAMEDIR.get().resolve(".cache/industrialnexus").resolve(sha256(content)).resolve(name);
        if (Files.isRegularFile(target) && Files.size(target) == content.length) return target;
        Files.createDirectories(target.getParent());
        Path temp = Files.createTempFile(target.getParent(), "nexus", ".tmp");
        try {
            Files.write(temp, content);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
        return target;
    }

    private static InputStream open(String resource) throws IOException {
        InputStream in = ForgeModuleLocator.class.getResourceAsStream(resource);
        if (in == null) throw new IOException("Missing from the Industrial Nexus jar: " + resource);
        return in;
    }

    private static String sha256(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String toString() { return name(); }
}
