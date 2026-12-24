package industrialnexus.oldest.of;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Pair;
import java.util.List;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.extensions.IForgeBakedModel;

public final class IForgeBakedModel_ {
    private IForgeBakedModel_() {}

    public static BakedModel applyTransform(IForgeBakedModel model, ItemTransforms.TransformType type, PoseStack pose, boolean left) { return ForgeHooksClient.handleCameraTransforms(pose, (BakedModel) model, type, left); }

    public static List<BakedModel> getRenderPasses(IForgeBakedModel model, ItemStack stack, boolean fabulous) {
        return model.isLayered() ? model.getLayerModels(stack, fabulous).stream().map(Pair::getFirst).toList() : List.of((BakedModel) model);
    }

    public static List<RenderType> getRenderTypes(IForgeBakedModel model, ItemStack stack, boolean fabulous) { return List.of(ItemBlockRenderTypes.getRenderType(stack, fabulous)); }
}
