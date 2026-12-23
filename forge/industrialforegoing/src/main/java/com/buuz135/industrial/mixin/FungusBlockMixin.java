package com.buuz135.industrial.mixin;

import com.buuz135.industrial.module.ModuleAgricultureHusbandry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FungusBlock.class)
public class FungusBlockMixin {
    @Redirect(method = "isValidBonemealTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean allowBonemealOnHydroponicBed(BlockState instance, Block block) {
        return instance.is(block) || instance.is(ModuleAgricultureHusbandry.HYDROPONIC_BED.getBlock());
    }
}
