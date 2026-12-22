package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import industrialnexus.neo.platform.ClientPlatform;
import org.jspecify.annotations.Nullable;

public interface IModelManagerExt {
    default <T> @Nullable T getStandaloneModel(StandaloneModelKey<T> key) { return ClientPlatform.get().standaloneModel(key); }
}
