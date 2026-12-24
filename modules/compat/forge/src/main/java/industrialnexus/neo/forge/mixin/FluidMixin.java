package industrialnexus.neo.forge.mixin;

import industrialnexus.neo.forge.FluidTypes;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Fluid.class)
public abstract class FluidMixin {
    @Inject(method = "getFluidType", at = @At("HEAD"), cancellable = true, remap = false)
    private void nexus$type(CallbackInfoReturnable<FluidType> info) {
        FluidType type = FluidTypes.of((Fluid) (Object) this);
        if (type != null) info.setReturnValue(type);
    }
}
