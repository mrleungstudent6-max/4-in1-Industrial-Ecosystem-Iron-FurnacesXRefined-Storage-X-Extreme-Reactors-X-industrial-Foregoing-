package industrialnexus.models.mixin;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import industrialnexus.models.CustomUnbakedBlockStateModel;
import net.minecraft.client.renderer.block.model.MultiVariant;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.reflect.Type;

@Mixin(MultiVariant.Deserializer.class)
public abstract class MultiVariantDeserializerMixin {
    @Inject(method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/MultiVariant;", at = @At("HEAD"), cancellable = true)
    private void nexus$custom(JsonElement json, Type type, JsonDeserializationContext context, CallbackInfoReturnable<MultiVariant> info) {
        MultiVariant custom = CustomUnbakedBlockStateModel.read(json);
        if (custom != null) info.setReturnValue(custom);
    }
}
