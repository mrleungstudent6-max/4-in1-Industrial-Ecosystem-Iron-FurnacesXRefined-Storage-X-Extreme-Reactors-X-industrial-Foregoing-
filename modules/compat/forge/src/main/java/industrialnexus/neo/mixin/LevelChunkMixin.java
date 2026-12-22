package industrialnexus.neo.mixin;

import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import net.minecraft.world.level.Level;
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

    @Inject(method = "setLoaded", at = @At("TAIL"))
    private void nexus$invalidate(boolean loaded, CallbackInfo info) { CapabilityHooks.invalidate(level, (LevelChunk) (Object) this); }
}
