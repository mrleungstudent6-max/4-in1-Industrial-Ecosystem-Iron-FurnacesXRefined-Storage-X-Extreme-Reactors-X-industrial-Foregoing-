package industrialnexus.oldest;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** In newer versions each world has such an object of its own. */
public record ModelDataManager(Level level) {
    public void requestRefresh(BlockEntity entity) { net.minecraftforge.client.model.ModelDataManager.requestModelDataRefresh(entity); }

    public ModelData getAt(BlockPos pos) { return AdaptLoader.data(net.minecraftforge.client.model.ModelDataManager.getModelData(level, pos)); }
}
