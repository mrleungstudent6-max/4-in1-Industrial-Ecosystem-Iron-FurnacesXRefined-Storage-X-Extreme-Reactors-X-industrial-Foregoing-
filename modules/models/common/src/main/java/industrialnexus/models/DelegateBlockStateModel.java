package industrialnexus.models;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Adds to the model that a block has already. */
public abstract class DelegateBlockStateModel implements BlockStateModel {
    protected final BakedModel delegate;

    protected DelegateBlockStateModel(BakedModel delegate) {
        this.delegate = delegate;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts) {
        parts.add(new BlockModelPart(delegate));
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts) {
        collectParts(random, parts);
    }

    @Override
    public TextureAtlasSprite particleIcon() {
        return delegate.getParticleIcon();
    }
}
