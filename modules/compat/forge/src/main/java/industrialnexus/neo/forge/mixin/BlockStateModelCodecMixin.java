package industrialnexus.neo.forge.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import industrialnexus.neo.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The two places where block state files name models. */
@Mixin(targets = {"net.minecraft.client.renderer.block.dispatch.BlockStateModelDispatcher$SimpleModelSelectors", "net.minecraft.client.renderer.block.dispatch.multipart.Selector"})
public abstract class BlockStateModelCodecMixin {
    @ModifyExpressionValue(method = {"<clinit>", "/^lambda\\$static\\$/"}, at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel$Unbaked;CODEC:Lcom/mojang/serialization/Codec;"))
    private static Codec<BlockStateModel.Unbaked> nexus$custom(Codec<BlockStateModel.Unbaked> vanilla) { return CustomUnbakedBlockStateModel.orVanilla(vanilla); }
}
