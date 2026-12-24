package industrialnexus.older.of;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class EntityRenderersEvent$AddLayers_ {
    private EntityRenderersEvent$AddLayers_() {}

    public static EntityRendererProvider.Context getContext(EntityRenderersEvent.AddLayers event) {
        Minecraft game = Minecraft.getInstance();
        return new EntityRendererProvider.Context(game.getEntityRenderDispatcher(), game.getItemRenderer(), game.getBlockRenderer(), game.getEntityRenderDispatcher().getItemInHandRenderer(), game.getResourceManager(), event.getEntityModels(), game.font);
    }
}
