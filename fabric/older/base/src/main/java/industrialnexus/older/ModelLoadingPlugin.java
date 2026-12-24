package industrialnexus.older;

import net.fabricmc.fabric.api.client.model.ModelLoadingRegistry;

/** Models that a mod makes itself. */
public interface ModelLoadingPlugin {
    void onInitializeModelLoader(ModelLoadingPlugin$Context context);

    static void register(ModelLoadingPlugin plugin) {
        ModelLoadingRegistry.INSTANCE.registerResourceProvider(resources -> {
            ModelLoadingPlugin$Context context = new ModelLoadingPlugin$Context();
            plugin.onInitializeModelLoader(context);
            ModelResolver resolver = context.resolveModel().invoker();
            return (id, more) -> resolver.resolveModel(new ModelResolver$Context(id, more::loadModel));
        });
    }
}
