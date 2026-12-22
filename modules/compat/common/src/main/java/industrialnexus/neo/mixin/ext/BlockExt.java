package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.level.block.Block.class)
public abstract class BlockExt implements industrialnexus.neo.ext.IBlockExt {}
