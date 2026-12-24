package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.core.component.DataComponentGetter.class)
public interface DataComponentGetterExt extends industrialnexus.neo.ext.IDataComponentGetterExt {}
