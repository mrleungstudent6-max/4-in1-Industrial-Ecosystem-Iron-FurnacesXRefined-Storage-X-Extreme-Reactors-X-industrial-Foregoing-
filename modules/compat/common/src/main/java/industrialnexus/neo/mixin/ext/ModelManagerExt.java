package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.client.resources.model.ModelManager.class)
public abstract class ModelManagerExt implements industrialnexus.neo.ext.IModelManagerExt {}
