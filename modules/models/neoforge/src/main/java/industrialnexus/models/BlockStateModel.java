package industrialnexus.models;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** A block model that picks its parts by the place of the block. */
public interface BlockStateModel extends PartedModel {
    ModelProperty<List<BlockModelPart>> PARTS = new ModelProperty<>();

    void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts);

    @Override
    default ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        List<BlockModelPart> parts = new ArrayList<>();
        collectParts(level, pos, state, RandomSource.create(state.getSeed(pos)), parts);
        return ModelData.builder().with(PARTS, List.copyOf(parts)).build();
    }

    private List<BlockModelPart> parts(ModelData data, RandomSource random) {
        List<BlockModelPart> known = data.get(PARTS);
        if (known != null) return known;
        List<BlockModelPart> parts = new ArrayList<>();
        collectParts(random, parts);
        return parts;
    }

    @Override
    default List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType layer) {
        List<BakedQuad> quads = new ArrayList<>();
        for (BlockModelPart part : parts(data, random)) {
            if (layer == null || state == null || part.model().getRenderTypes(state, random, ModelData.EMPTY).contains(layer)) quads.addAll(part.model().getQuads(state, side, random, ModelData.EMPTY, layer));
        }
        return quads;
    }

    @Override
    default ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        List<ChunkRenderTypeSet> layers = new ArrayList<>();
        for (BlockModelPart part : parts(data, random)) layers.add(part.model().getRenderTypes(state, random, ModelData.EMPTY));
        return ChunkRenderTypeSet.union(layers);
    }

    @Override
    default TextureAtlasSprite getParticleIcon(ModelData data) {
        return particleIcon();
    }
}
