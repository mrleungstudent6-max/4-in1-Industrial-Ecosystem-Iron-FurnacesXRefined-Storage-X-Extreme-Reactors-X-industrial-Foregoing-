package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.server.level.ServerPlayer.class)
public abstract class ServerPlayerExt implements industrialnexus.neo.ext.IServerPlayerExt {}
