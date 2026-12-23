package industrialnexus.neo.fabric.mixin;

import industrialnexus.neo.ext.IBlockEntityExt;
import industrialnexus.neo.neoforge.client.model.data.ModelData;
import net.fabricmc.fabric.api.blockview.v2.RenderDataBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = BlockEntity.class, priority = 1100)
// Fabric adds the same method itself; the later mixin wins.
public abstract class BlockEntityMixin implements RenderDataBlockEntity {
    @Override
    public @Nullable Object getRenderData() {
        ModelData data = ((IBlockEntityExt) this).getModelData();
        return data == ModelData.EMPTY ? null : data;
    }
}
