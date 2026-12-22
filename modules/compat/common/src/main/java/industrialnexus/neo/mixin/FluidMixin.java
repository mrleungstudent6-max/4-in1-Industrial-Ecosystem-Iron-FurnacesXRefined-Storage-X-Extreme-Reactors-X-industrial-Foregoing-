package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.ExtraFluidProperties;
import industrialnexus.neo.ext.IFluidExt;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Fluid.class)
public abstract class FluidMixin implements IFluidExt {
    @Unique
    private ExtraFluidProperties nexus$extra;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void nexus$init(Fluid.Properties properties, CallbackInfo info) { nexus$extra = properties.nexus$extra(); }

    @Override
    public ExtraFluidProperties nexus$extra() { return nexus$extra; }
}
