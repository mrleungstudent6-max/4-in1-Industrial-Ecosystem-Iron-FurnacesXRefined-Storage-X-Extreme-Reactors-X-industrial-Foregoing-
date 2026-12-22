package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.item.DyeColor.class)
public abstract class DyeColorExt implements industrialnexus.neo.ext.IDyeColorExt {}
