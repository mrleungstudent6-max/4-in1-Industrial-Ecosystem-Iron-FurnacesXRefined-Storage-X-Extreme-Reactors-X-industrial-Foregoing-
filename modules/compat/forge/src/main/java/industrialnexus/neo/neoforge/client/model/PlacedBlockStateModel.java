package industrialnexus.neo.neoforge.client.model;

import java.util.List;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jspecify.annotations.Nullable;

/** A model that needs to know where the block is. Forge tells that before it asks for the parts, so it waits in the model data. */
public interface PlacedBlockStateModel extends BlockStateModel {
    ModelProperty<Place> PLACE = new ModelProperty<>();

    @Override
    default ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return ModelData.builder().with(PLACE, new Place(level, pos.immutable(), state)).build();
    }

    @Override
    default void collectParts(RandomSource random, List<BlockModelPart> parts, ModelData data, @Nullable ChunkSectionLayer layer) {
        Place place = data.get(PLACE);
        if (place == null) collectParts(random, parts);
        else collectParts(place.level, place.pos, place.state, random, parts);
    }

    void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts);

    record Place(BlockAndTintGetter level, BlockPos pos, BlockState state) {}
}
