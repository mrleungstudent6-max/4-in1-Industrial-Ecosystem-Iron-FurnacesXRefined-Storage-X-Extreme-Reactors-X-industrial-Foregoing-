package industrialnexus.older;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** The same for classes that only clients have. */
public final class AdaptClient {
    private AdaptClient() {}

    public static PoseStack pose(GuiGraphics graphics) { return graphics.pose(); }

    public static GuiGraphics graphics(PoseStack pose) { return new GuiGraphics(pose); }

    /** The number is how far in front the picture has to be. */
    public static GuiGraphics graphics(PoseStack pose, int z) { return new GuiGraphics(pose); }

    public static ItemRenderer items() { return Minecraft.getInstance().getItemRenderer(); }

    public static int height() { return 0; }

    public static ScreenRectangle area(Rect2i r) { return new ScreenRectangle(r.getX(), r.getY(), r.getWidth(), r.getHeight()); }

    public static Rect2i area(ScreenRectangle r) { return new Rect2i(r.x(), r.y(), r.width(), r.height()); }

    public static @Nullable Level here() { return Minecraft.getInstance().level; }

    public static Function<ResourceLocation, UnbakedModel> models(ModelBakery models) { return models::getModel; }
}
