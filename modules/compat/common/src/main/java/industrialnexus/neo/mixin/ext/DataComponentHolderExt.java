package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.core.component.DataComponentHolder.class)
public interface DataComponentHolderExt extends industrialnexus.neo.ext.IDataComponentHolderExt {}
