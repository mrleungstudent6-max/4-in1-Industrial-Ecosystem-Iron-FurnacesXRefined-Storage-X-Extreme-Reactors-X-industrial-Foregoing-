package industrialnexus.neo.forge.client;

import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import industrialnexus.neo.platform.ClientPlatform;
import org.jspecify.annotations.Nullable;

public final class ForgeClientPlatform implements ClientPlatform {
    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable T standaloneModel(StandaloneModelKey<T> key) { return (T) ExtraModels.baked.get(key); }
}
