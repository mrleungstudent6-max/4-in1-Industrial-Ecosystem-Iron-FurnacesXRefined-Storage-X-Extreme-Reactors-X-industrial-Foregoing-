package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.core.HolderLookup.Provider.class)
public interface HolderLookupProviderExt extends industrialnexus.neo.ext.IHolderProviderExt {}
