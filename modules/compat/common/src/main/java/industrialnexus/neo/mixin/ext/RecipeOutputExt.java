package industrialnexus.neo.mixin.ext;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(net.minecraft.data.recipes.RecipeOutput.class)
public interface RecipeOutputExt extends industrialnexus.neo.ext.IRecipeOutputExt {}
