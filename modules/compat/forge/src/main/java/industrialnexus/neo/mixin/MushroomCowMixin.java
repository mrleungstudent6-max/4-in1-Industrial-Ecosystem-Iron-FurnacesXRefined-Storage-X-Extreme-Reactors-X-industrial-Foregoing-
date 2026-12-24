package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import industrialnexus.neo.ext.IEntityExt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MushroomCow.class)
public abstract class MushroomCowMixin {
    /** Mushrooms go straight into the world and not through spawnAtLocation, where drops are captured. */
    @WrapOperation(method = "shear", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean nexus$drop(Level level, Entity drop, Operation<Boolean> original) {
        var captured = ((IEntityExt) this).captureDrops();
        return captured != null && drop instanceof ItemEntity item ? captured.add(item) : original.call(level, drop);
    }
}
