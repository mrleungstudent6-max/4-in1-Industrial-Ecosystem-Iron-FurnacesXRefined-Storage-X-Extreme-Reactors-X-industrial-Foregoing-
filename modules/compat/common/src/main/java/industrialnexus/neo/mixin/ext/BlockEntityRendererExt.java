package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.client.renderer.blockentity.BlockEntityRenderer.class)
public interface BlockEntityRendererExt<T extends net.minecraft.world.level.block.entity.BlockEntity> extends industrialnexus.neo.ext.IBlockEntityRendererExt<T> {}
