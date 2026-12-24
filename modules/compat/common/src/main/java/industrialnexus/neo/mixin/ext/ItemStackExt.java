package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.item.ItemStack.class)
public abstract class ItemStackExt implements industrialnexus.neo.ext.IItemStackExt {}
