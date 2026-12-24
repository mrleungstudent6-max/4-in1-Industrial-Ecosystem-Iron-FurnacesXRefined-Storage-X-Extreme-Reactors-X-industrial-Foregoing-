package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.entity.Shearable.class)
public interface ShearableExt extends industrialnexus.neo.neoforge.common.IShearable {}
