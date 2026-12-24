package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.core.Holder.class)
public interface HolderExt<T> extends industrialnexus.neo.ext.IHolderExt<T> {}
