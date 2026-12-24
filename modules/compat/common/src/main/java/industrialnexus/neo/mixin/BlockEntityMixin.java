package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.IBlockEntityExt;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
public abstract class BlockEntityMixin implements IBlockEntityExt {
    @Inject(method = {"setRemoved", "clearRemoved"}, at = @At("TAIL"))
    private void nexus$invalidate(CallbackInfo info) { invalidateCapabilities(); }
}
