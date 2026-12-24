package industrialnexus.older.mixin;

import industrialnexus.older.RenderDataBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin implements RenderDataBlockEntity {}
