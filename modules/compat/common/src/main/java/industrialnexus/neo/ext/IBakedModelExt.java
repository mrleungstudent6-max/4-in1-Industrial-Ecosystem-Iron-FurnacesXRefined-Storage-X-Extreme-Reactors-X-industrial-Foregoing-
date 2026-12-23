package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.client.model.data.ModelData;
import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Methods that NeoForge adds to block models. */
public interface IBakedModelExt {
    default BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
        ((BakedModel) this).getTransforms().getTransform(context).apply(leftHand, pose);
        return (BakedModel) this;
    }

    default List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) { return List.of((BakedModel) this); }

    default List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) { return List.of(ItemBlockRenderTypes.getRenderType(stack, fabulous)); }

    default List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) { return ((BakedModel) this).getQuads(state, side, random); }
}
