package industrialnexus.oldest;

import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.model.data.IModelData;
import org.jetbrains.annotations.Nullable;

/** What methods of Forge get when they had other parameters. */
public final class AdaptLoader {
    private AdaptLoader() {}

    /** The bundled models only ask for what the bundled block entities say. */
    public static ModelData data(@Nullable IModelData data) { return data instanceof ModelData ours ? ours : ModelData.EMPTY; }

    public static @Nullable RenderType layer() { return MinecraftForgeClient.getRenderType(); }

    public static boolean right() { return false; }
}
