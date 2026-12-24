package industrialnexus.loader;

import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.apache.maven.artifact.versioning.InvalidVersionSpecificationException;
import org.apache.maven.artifact.versioning.VersionRange;

/**
 * One entry of nexus-modules.properties.
 *
 * @param id            the module's mod ID
 * @param jar           the bundled jar, or null when this build does not contain the module
 * @param missingReason why there is no jar
 * @param version       the version of the bundled jar, for the modules that need it; null when no module does
 * @param libraryOf     the only module that uses this one, or null. A library has no switch of its own.
 */
record ModuleDefinition(String id, String name, String jar, String missingReason, String version,
                        String libraryOf, List<Requirement> requires) {

    record Requirement(String modId, String name, VersionRange range) {}

    static List<ModuleDefinition> readAll(Properties properties) throws InvalidVersionSpecificationException {
        List<ModuleDefinition> modules = new ArrayList<>();
        for (String id : properties.getProperty("modules").split(",")) {
            List<Requirement> requires = new ArrayList<>();
            String value = properties.getProperty(id + ".requires", "");
            // Version ranges contain commas as well, so only split at one that follows the end of a range.
            for (String entry : value.isEmpty() ? new String[0] : value.split("(?<=[)\\]]),")) {
                String[] parts = entry.split("\\|");
                requires.add(new Requirement(parts[0], parts[1], VersionRange.createFromVersionSpec(parts[2])));
            }
            modules.add(new ModuleDefinition(
                    id,
                    properties.getProperty(id + ".name"),
                    properties.getProperty(id + ".jar"),
                    properties.getProperty(id + ".missing", ""),
                    properties.getProperty(id + ".version"),
                    properties.getProperty(id + ".library-of"),
                    List.copyOf(requires)));
        }
        return modules;
    }
}
