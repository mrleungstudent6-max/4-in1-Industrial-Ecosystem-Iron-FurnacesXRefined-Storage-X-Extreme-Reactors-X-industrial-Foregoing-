package industrialnexus.neo.mixin;

import industrialnexus.neo.ext.ExtraFluidProperties;
import industrialnexus.neo.ext.IFluidPropertiesExt;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Fluid.Properties.class)
public abstract class FluidPropertiesMixin implements IFluidPropertiesExt {
    @Unique
    private ExtraFluidProperties nexus$extra;

    @Override
    public ExtraFluidProperties nexus$extra() {
        if (nexus$extra == null) nexus$extra = new ExtraFluidProperties();
        return nexus$extra;
    }
}
