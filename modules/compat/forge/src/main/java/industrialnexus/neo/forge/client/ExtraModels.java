package industrialnexus.neo.forge.client;

import com.mojang.logging.LogUtils;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import industrialnexus.neo.neoforge.client.model.standalone.UnbakedStandaloneModel;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;

/** Models that belong to no block and no item. */
public final class ExtraModels {
    private static volatile Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> unbaked = Map.of();
    static volatile Map<StandaloneModelKey<?>, Object> baked = Map.of();

    private ExtraModels() {}

    public static void discover(Consumer<ResolvableModel> roots) {
        Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> models = new HashMap<>();
        ModLoader.post(new ModelEvent.RegisterStandalone(models));
        models.values().forEach(roots);
        unbaked = models;
    }

    public static void bake(ModelBaker baker) {
        Map<StandaloneModelKey<?>, Object> result = new HashMap<>();
        unbaked.forEach((key, model) -> {
            try {
                result.put(key, model.bake(baker, key::toString));
            } catch (RuntimeException e) {
                LogUtils.getLogger().warn("Unable to bake {}", key, e);
            }
        });
        baked = result;
    }
}
