package industrialnexus.neo.platform;

import java.util.ServiceLoader;

/** Finds the part of the compatibility layer that belongs to the mod loader in use. */
public final class Services {
    public static final Platform PLATFORM = load(Platform.class);

    private Services() {}

    static <T> T load(Class<T> type) {
        return ServiceLoader.load(type, Services.class.getClassLoader()).findFirst()
                .orElseThrow(() -> new IllegalStateException("Industrial Nexus does not support this mod loader"));
    }
}
