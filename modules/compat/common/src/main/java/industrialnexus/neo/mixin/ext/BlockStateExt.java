package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.level.block.state.BlockState.class)
public abstract class BlockStateExt implements industrialnexus.neo.ext.IBlockStateExt {}
