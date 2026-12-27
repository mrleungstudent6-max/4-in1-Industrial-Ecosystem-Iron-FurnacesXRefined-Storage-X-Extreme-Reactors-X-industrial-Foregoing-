package industrialnexus.models.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.ARGB;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** What an item shows at one moment, to be drawn later. */
public final class ItemStackRenderState {
    private final List<LayerRenderState> layers = new ArrayList<>();
    ItemDisplayContext context = ItemDisplayContext.NONE;
    boolean left;
    boolean foil;

    public LayerRenderState newLayer() {
        LayerRenderState layer = new LayerRenderState();
        layers.add(layer);
        return layer;
    }

    public void clear() {
        layers.clear();
        context = ItemDisplayContext.NONE;
        left = false;
        foil = false;
    }

    public boolean isEmpty() {
        return layers.isEmpty();
    }

    @Nullable BakedModel first() {
        return layers.isEmpty() ? null : layers.getFirst().model;
    }

    public @Nullable TextureAtlasSprite pickParticleIcon(RandomSource random) {
        return layers.isEmpty() ? null : layers.get(random.nextInt(layers.size())).model.getParticleIcon();
    }

    public void render(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        for (LayerRenderState layer : layers) layer.render(pose, buffers, light, overlay);
    }

    public final class LayerRenderState {
        private BakedModel model = industrialnexus.models.FixedModel.EMPTY;
        private @Nullable RenderType type;
        private int[] tints = new int[0];
        private @Nullable SpecialModelRenderer<Object> special;
        private @Nullable Object argument;
        private @Nullable ItemStack whole;

        public void setupBlockModel(BakedModel model, RenderType type) {
            this.model = model;
            this.type = type;
        }

        @SuppressWarnings("unchecked")
        public <T> void setupSpecialModel(SpecialModelRenderer<T> renderer, @Nullable T argument, BakedModel model) {
            this.model = model;
            this.special = (SpecialModelRenderer<Object>) renderer;
            this.argument = argument;
        }

        void setTints(int[] tints) {
            this.tints = tints;
        }

        /** An item that the game draws. */
        void setWhole(ItemStack stack, BakedModel model) {
            this.whole = stack;
            this.model = model;
        }

        private void render(PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (whole != null) {
                Minecraft.getInstance().getItemRenderer().render(whole, context, left, pose, buffers, light, overlay, model);
                return;
            }
            pose.pushPose();
            model.getTransforms().getTransform(context).apply(left, pose);
            pose.translate(-0.5F, -0.5F, -0.5F);
            if (special != null) special.render(argument, context, pose, buffers, light, overlay, foil);
            else if (type != null) quads(pose.last(), ItemRenderer.getFoilBuffer(buffers, type, true, foil), light, overlay);
            pose.popPose();
        }

        private void quads(PoseStack.Pose pose, VertexConsumer output, int light, int overlay) {
            RandomSource random = RandomSource.create();
            for (int i = 0; i <= 6; i++) {
                random.setSeed(42);
                Direction side = i == 6 ? null : Direction.from3DDataValue(i);
                for (BakedQuad quad : model.getQuads(null, side, random)) {
                    int color = quad.isTinted() && quad.getTintIndex() < tints.length ? tints[quad.getTintIndex()] : -1;
                    output.putBulkData(pose, quad, ARGB.red(color) / 255F, ARGB.green(color) / 255F, ARGB.blue(color) / 255F, ARGB.alpha(color) / 255F, light, overlay);
                }
            }
        }
    }
}
