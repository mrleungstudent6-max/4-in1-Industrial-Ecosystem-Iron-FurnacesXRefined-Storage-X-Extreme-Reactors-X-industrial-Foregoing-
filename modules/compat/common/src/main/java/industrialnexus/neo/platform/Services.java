package industrialnexus.neo.platform;

import java.util.ServiceLoader;

/** Finds the part of the compatibility layer that belongs to the mod loader in use. */
public final class Services {
    public static final Platform PLATFORM = ServiceLoader.load(Platform.class, Services.class.getClassLoader()).findFirst()
            .orElseThrow(() -> new IllegalStateException("Industrial Nexus does not support this mod loader"));

    private Services() {}
}
