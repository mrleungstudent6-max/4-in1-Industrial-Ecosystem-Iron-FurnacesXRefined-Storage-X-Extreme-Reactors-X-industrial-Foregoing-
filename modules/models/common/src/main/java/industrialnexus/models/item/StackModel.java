package industrialnexus.models.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** Takes an item with a model of this kind through the places that only know models of the game. It is held and lit like its first layer. */
public record StackModel(ItemModel model, BakedModel first, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) implements BakedModel {
    static BakedModel of(ItemModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner, int seed) {
        BakedModel simple = model.simple(stack, level, owner, seed);
        if (simple != null) return simple;
        ItemStackRenderState state = new ItemStackRenderState();
        model.update(state, stack, ItemModelResolver.INSTANCE, ItemDisplayContext.NONE, level, owner, seed);
        BakedModel first = state.first();
        return new StackModel(model, first == null ? industrialnexus.models.FixedModel.EMPTY : first, level, owner, seed);
    }

    public void render(ItemStack stack, ItemDisplayContext context, boolean left, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStackRenderState state = new ItemStackRenderState();
        state.context = context;
        state.left = left;
        state.foil = stack.hasFoil();
        model.update(state, stack, ItemModelResolver.INSTANCE, context, level, owner, seed);
        state.render(pose, buffers, light, overlay);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return first.getQuads(state, side, random);
    }

    @Override
    public boolean useAmbientOcclusion() {
        return first.useAmbientOcclusion();
    }

    @Override
    public boolean isGui3d() {
        return first.isGui3d();
    }

    @Override
    public boolean usesBlockLight() {
        return first.usesBlockLight();
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return first.getParticleIcon();
    }

    @Override
    public ItemTransforms getTransforms() {
        return first.getTransforms();
    }
}
