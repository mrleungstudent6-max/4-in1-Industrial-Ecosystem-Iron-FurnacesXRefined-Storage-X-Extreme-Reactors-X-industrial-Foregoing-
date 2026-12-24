package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.FreshBlockEntities;
import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import java.util.List;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunk.class)
public abstract class LevelChunkMixin {
    @Shadow
    @Final
    private Level level;

    @Inject(method = "addAndRegisterBlockEntity", at = @At("TAIL"))
    private void nexus$added(BlockEntity entity, CallbackInfo info) { ((FreshBlockEntities) level).nexus$add(List.of(entity)); }

    @Inject(method = "registerAllBlockEntitiesAfterLevelLoad", at = @At("TAIL"))
    private void nexus$loaded(CallbackInfo info) { ((FreshBlockEntities) level).nexus$add(((LevelChunk) (Object) this).getBlockEntities().values()); }

    @Inject(method = "clearAllBlockEntities", at = @At("HEAD"))
    private void nexus$unloaded(CallbackInfo info) { List.copyOf(((LevelChunk) (Object) this).getBlockEntities().values()).forEach(BlockEntity::onChunkUnloaded); }

    @Inject(method = "setLoaded", at = @At("TAIL"))
    private void nexus$invalidate(boolean loaded, CallbackInfo info) { CapabilityHooks.invalidate(level, (LevelChunk) (Object) this); }
}
