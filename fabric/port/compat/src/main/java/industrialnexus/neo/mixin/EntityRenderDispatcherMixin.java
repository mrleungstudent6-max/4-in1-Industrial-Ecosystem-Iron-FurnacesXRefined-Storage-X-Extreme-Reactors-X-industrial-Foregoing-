package industrialnexus.neo.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import industrialnexus.back.PlayerSkin$Model;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.client.event.EntityRenderersEvent;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Shadow
    private Map<EntityType<?>, EntityRenderer<?>> renderers;
    @Shadow
    private Map<String, EntityRenderer<? extends Player>> playerRenderers;

    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void nexus$layers(ResourceManager resources, CallbackInfo info, @Local EntityRendererProvider.Context context) {
        Map<PlayerSkin$Model, EntityRenderer<? extends Player>> skins = new EnumMap<>(PlayerSkin$Model.class);
        for (PlayerSkin$Model model : PlayerSkin$Model.values()) if (playerRenderers.containsKey(model.id())) skins.put(model, playerRenderers.get(model.id()));
        ModLoader.post(new EntityRenderersEvent.AddLayers(renderers, skins, context));
    }
}
