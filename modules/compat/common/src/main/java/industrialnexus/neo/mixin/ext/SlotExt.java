package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.inventory.Slot.class)
public abstract class SlotExt implements industrialnexus.neo.ext.ISlotExt {}
