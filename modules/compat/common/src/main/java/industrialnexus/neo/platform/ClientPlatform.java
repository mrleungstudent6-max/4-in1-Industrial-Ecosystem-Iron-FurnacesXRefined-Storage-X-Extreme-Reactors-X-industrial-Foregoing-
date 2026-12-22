package industrialnexus.neo.platform;

import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import org.jspecify.annotations.Nullable;

/** The part of {@link Platform} that only exists on clients. */
public interface ClientPlatform {
    <T> @Nullable T standaloneModel(StandaloneModelKey<T> key);

    static ClientPlatform get() { return Holder.INSTANCE; }

    final class Holder {
        private static final ClientPlatform INSTANCE = Services.load(ClientPlatform.class);

        private Holder() {}
    }
}
