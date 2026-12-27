package industrialnexus.models.mixin;

import industrialnexus.models.item.ItemModels;
import industrialnexus.models.item.TopItemModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.ModelDiscovery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.Set;

@Mixin(ModelDiscovery.class)
public abstract class ModelDiscoveryMixin {
    @Unique
    private static final ThreadLocal<Map<ResourceLocation, TopItemModel>> nexus$ITEMS = new ThreadLocal<>();

    @Shadow
    private void registerTopModel(ModelResourceLocation id, UnbakedModel model) {}

    /** The items that have a file of a later version need none of this version. */
    @Inject(method = "listMandatoryModels", at = @At("RETURN"))
    private static void nexus$known(CallbackInfoReturnable<Set<ModelResourceLocation>> info) {
        Map<ResourceLocation, TopItemModel> items = ItemModels.load(Minecraft.getInstance().getResourceManager());
        items.keySet().forEach(id -> info.getReturnValue().remove(ModelResourceLocation.inventory(id)));
        nexus$ITEMS.set(items);
    }

    @Inject(method = "registerStandardModels", at = @At("TAIL"))
    private void nexus$items(CallbackInfo info) {
        nexus$ITEMS.get().forEach((id, model) -> registerTopModel(ModelResourceLocation.inventory(id), model));
        nexus$ITEMS.remove();
    }
}
