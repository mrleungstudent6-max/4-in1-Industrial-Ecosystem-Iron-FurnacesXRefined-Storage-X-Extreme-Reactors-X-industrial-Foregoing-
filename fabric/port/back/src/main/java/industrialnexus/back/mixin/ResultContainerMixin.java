package industrialnexus.back.mixin;

import industrialnexus.back.RecipeCraftingHolder;
import net.minecraft.world.inventory.ResultContainer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ResultContainer.class)
public abstract class ResultContainerMixin implements RecipeCraftingHolder {}
