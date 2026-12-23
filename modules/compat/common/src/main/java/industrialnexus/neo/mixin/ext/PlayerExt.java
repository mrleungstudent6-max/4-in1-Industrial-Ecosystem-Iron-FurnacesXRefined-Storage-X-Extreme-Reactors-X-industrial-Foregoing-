package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.entity.player.Player.class)
public abstract class PlayerExt implements industrialnexus.neo.ext.IPlayerExt {}
