package industrialnexus.back.mixin;

import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import industrialnexus.back.Back;
import industrialnexus.back.Components;
import industrialnexus.back.of.ItemStack_;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The results of our recipes may have components. */
@Mixin(ShapedRecipe.class)
public abstract class ShapedRecipeMixin {
    @Inject(method = "itemStackFromJson", at = @At("RETURN"))
    private static void nexus$components(JsonObject json, CallbackInfoReturnable<ItemStack> info) {
        if (json.has("components")) Back.orThrow(Components.VALUES.parse(JsonOps.INSTANCE, json.get("components"))).forEach((type, value) -> ItemStack_.set(info.getReturnValue(), type, value));
    }
}
