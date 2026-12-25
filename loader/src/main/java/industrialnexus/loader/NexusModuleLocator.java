package industrialnexus.loader;


import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModLoadingIssue;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import net.neoforged.neoforgespi.locating.IncompatibleFileReporting;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.slf4j.Logger;

/**
 * Hands the bundled mod jars to FML, leaving out the ones that cannot or should not run.
 * <p>
 * This happens before FML scans, verifies or class-loads any of them. A module that is left out therefore
 * contributes nothing at all: no classes, mixins, registrations, recipes or assets.
 */
public final class NexusModuleLocator implements IDependencyLocator {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String JAR_ROOT = "/META-INF/nexus-modules/";
    private static final String CORE_JAR = "core.jar";
    /** Interfaces that the bundled mods use and that this NeoForge does not have. */
    private static final String TRANSFER_JAR = "transfer.jar";

    @Override
    public void scanMods(List<IModFile> loadedMods, IDiscoveryPipeline pipeline) {
        try {
            Map<String, ArtifactVersion> installed = installedMods(loadedMods);
            ModuleSettings settings = ModuleSettings.load(
                    FMLPaths.CONFIGDIR.get().resolve("industrialnexus-modules.properties"));

            addJar(CORE_JAR, pipeline);
            addJar(TRANSFER_JAR, pipeline);
            for (ModuleDefinition module : ModuleDefinition.readAll(readDefinitions())) {
                ModuleDecision decision = ModuleDecision.decide(module, 
                        settings.isEnabled(module.libraryOf() != null ? module.libraryOf() : module.id()), installed);
                LOGGER.info("[Industrial Nexus] {}: {}", module.name(), decision.message());
                if (decision.load()) {
                    addJar(module.jar(), pipeline);
                    if (module.version() != null) {
                        installed.put(module.id(), new DefaultArtifactVersion(module.version()));
                    }
                }
            }
            settings.save();
        } catch (Exception e) {
            LOGGER.error("[Industrial Nexus] Could not load the bundled modules", e);
            pipeline.addIssue(ModLoadingIssue
                    .error("fml.modloadingissue.technical_error", "Industrial Nexus could not load its modules")
                    .withCause(e));
        }
    }

    private static Map<String, ArtifactVersion> installedMods(List<IModFile> modFiles) {
        Map<String, ArtifactVersion> result = new HashMap<>();
        for (IModFile file : modFiles) {
            for (IModInfo mod : file.getModInfos()) {
                result.put(mod.getModId(), mod.getVersion());
            }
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

    private static void addJar(String name, IDiscoveryPipeline pipeline) throws IOException {
        pipeline.addPath(extract(name), ModFileDiscoveryAttributes.DEFAULT, IncompatibleFileReporting.ERROR);
    }

    /**
     * Copies a bundled jar to a directory named after its content, so different versions never overwrite each other.
     */
    private static Path extract(String name) throws IOException {
        byte[] content;
        try (InputStream in = open(JAR_ROOT + name)) {
            content = in.readAllBytes();
        }
        Path target = FMLPaths.GAMEDIR.get().resolve(".cache/industrialnexus").resolve(sha256(content)).resolve(name);
        if (Files.isRegularFile(target) && Files.size(target) == content.length) {
            return target;
        }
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
        InputStream in = NexusModuleLocator.class.getResourceAsStream(resource);
        if (in == null) {
            throw new IOException("Missing from the Industrial Nexus jar: " + resource);
        }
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
    public String toString() {
        return "industrial nexus modules";
    }
}
