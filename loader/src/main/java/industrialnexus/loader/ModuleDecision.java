package industrialnexus.loader;

import java.util.Map;

import org.apache.maven.artifact.versioning.ArtifactVersion;

/**
 * Whether a module loads, and the sentence that explains it in the log.
 */
record ModuleDecision(boolean load, String message) {

    static ModuleDecision decide(ModuleDefinition module, boolean enabled, Map<String, ArtifactVersion> installed) {
        if (module.jar() == null) {
            return skip("not included. " + module.missingReason() + ".");
        }
        if (!enabled && module.libraryOf() != null) {
            return skip("not needed, because " + module.libraryOf() + " is disabled.");
        }
        if (!enabled) {
            return skip("disabled in config/industrialnexus-modules.properties.");
        }
        if (installed.containsKey(module.id())) {
            return skip("the separately installed version " + installed.get(module.id()) + " is used instead.");
        }
        for (ModuleDefinition.Requirement required : module.requires()) {
            ArtifactVersion version = installed.get(required.modId());
            if (version == null) {
                return skip("disabled because " + required.name() + " is not installed. "
                        + "Install " + required.name() + " to enable it; the other modules are not affected.");
            }
            if (!required.range().containsVersion(version)) {
                return skip("disabled because " + required.name() + " " + version + " is installed, but "
                        + required.range() + " is needed; the other modules are not affected.");
            }
        }
        return new ModuleDecision(true, "enabled.");
    }

    private static ModuleDecision skip(String message) {
        return new ModuleDecision(false, message);
    }
}
