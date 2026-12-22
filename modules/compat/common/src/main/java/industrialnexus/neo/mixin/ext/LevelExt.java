package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.world.level.Level.class)
public abstract class LevelExt implements industrialnexus.neo.ext.ILevelExt {}
