package industrialnexus.oldest.of;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

public final class ModelBlockRenderer_ {
    private ModelBlockRenderer_() {}

    public static void tesselateBlock(ModelBlockRenderer renderer, BlockAndTintGetter level, BakedModel model, BlockState state, BlockPos pos, PoseStack pose, VertexConsumer into, boolean hideInside, Random random, long seed, int overlay) { renderer.tesselateBlock(level, model, state, pos, pose, into, hideInside, random, seed, overlay); }
}
