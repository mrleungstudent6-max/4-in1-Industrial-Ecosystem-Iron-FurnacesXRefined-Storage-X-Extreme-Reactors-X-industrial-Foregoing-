package industrialnexus.older;

import net.minecraft.client.resources.model.UnbakedModel;
import org.jetbrains.annotations.Nullable;

public interface ModelResolver {
    @Nullable UnbakedModel resolveModel(ModelResolver$Context context);
}
