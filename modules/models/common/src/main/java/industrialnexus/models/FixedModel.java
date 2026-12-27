package industrialnexus.models;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;

/** A model of quads that no neighbour hides. */
public record FixedModel(List<BakedQuad> quads, boolean usesBlockLight, boolean isGui3d, ItemTransforms getTransforms, @Nullable TextureAtlasSprite getParticleIcon) implements BakedModel {
    /** Shows nothing and changes nothing. */
    public static final BakedModel EMPTY = new FixedModel(List.of(), false, false, ItemTransforms.NO_TRANSFORMS, null);

    static ItemTransforms always(ItemTransform transform) {
        return new ItemTransforms(transform, transform, transform, transform, transform, transform, transform, transform);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return side == null ? quads : List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }
}
