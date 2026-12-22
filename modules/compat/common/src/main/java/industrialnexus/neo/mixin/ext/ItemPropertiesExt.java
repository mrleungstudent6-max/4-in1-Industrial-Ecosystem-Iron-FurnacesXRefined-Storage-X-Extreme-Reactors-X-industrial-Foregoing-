package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.item.Item.Properties.class)
public abstract class ItemPropertiesExt implements industrialnexus.neo.ext.IItemPropertiesExt {}
