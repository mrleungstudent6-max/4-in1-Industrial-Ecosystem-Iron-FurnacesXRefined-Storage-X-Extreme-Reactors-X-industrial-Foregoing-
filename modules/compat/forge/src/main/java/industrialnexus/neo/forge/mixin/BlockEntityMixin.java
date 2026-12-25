package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.ext.IBlockEntityExt;
import industrialnexus.neo.forge.ForgePlatform;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.common.extensions.IForgeBlockEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Forge carries what a block entity tells its model; ours is one property of that. */
@Mixin(value = BlockEntity.class, priority = 900)
public abstract class BlockEntityMixin implements IForgeBlockEntity {
    @Override
    public ModelData getModelData() {
        var data = ((IBlockEntityExt) this).nexusModelData();
        return data == industrialnexus.neo.neoforge.client.model.data.ModelData.EMPTY ? ModelData.EMPTY : ModelData.builder().with(ForgePlatform.MODEL_DATA, data).build();
    }
}
