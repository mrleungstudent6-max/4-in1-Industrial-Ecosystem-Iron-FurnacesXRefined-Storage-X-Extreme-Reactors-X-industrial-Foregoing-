package industrialnexus.neo.fabric.client;

import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import industrialnexus.neo.platform.ClientPlatform;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

public final class FabricClientPlatform implements ClientPlatform {
    private static final Map<StandaloneModelKey<?>, ExtraModelKey<?>> KEYS = new ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    static <T> ExtraModelKey<T> key(StandaloneModelKey<T> key) { return (ExtraModelKey<T>) KEYS.computeIfAbsent(key, k -> ExtraModelKey.create(k::toString)); }

    @Override
    public <T> @Nullable T standaloneModel(StandaloneModelKey<T> key) { return Minecraft.getInstance().getModelManager().getModel(key(key)); }
}
