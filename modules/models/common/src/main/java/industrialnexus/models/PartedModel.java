package industrialnexus.models;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** What a model of parts tells the game when no place is known. */
interface PartedModel extends BakedModel {
    void collectParts(RandomSource random, List<BlockModelPart> parts);

    TextureAtlasSprite particleIcon();

    @Override
    default List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        List<BlockModelPart> parts = new ArrayList<>();
        collectParts(random, parts);
        List<BakedQuad> quads = new ArrayList<>();
        for (BlockModelPart part : parts) quads.addAll(part.model().getQuads(state, side, random));
        return quads;
    }

    @Override
    default boolean useAmbientOcclusion() {
        return true;
    }

    @Override
    default boolean isGui3d() {
        return true;
    }

    @Override
    default boolean usesBlockLight() {
        return true;
    }

    @Override
    default TextureAtlasSprite getParticleIcon() {
        return particleIcon();
    }

    @Override
    default ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    default boolean isCustomRenderer() {
        return false;
    }
}
