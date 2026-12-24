package industrialnexus.neo.neoforge.client.model;

import java.util.List;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** A model that adds something to another one. */
public abstract class DelegateBlockStateModel implements PlacedBlockStateModel {
    protected final BlockStateModel delegate;

    protected DelegateBlockStateModel(BlockStateModel delegate) { this.delegate = delegate; }

    @Override
    public void collectParts(RandomSource random, List<BlockModelPart> parts) { delegate.collectParts(random, parts); }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts) {
        delegate.collectParts(random, parts, delegate.getModelData(level, pos, state, ModelData.EMPTY), null);
    }

    @Override
    public TextureAtlasSprite particleIcon() { return delegate.particleIcon(); }
}
