package industrialnexus.back;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;

public final class BackClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Back.client = () -> {
            Minecraft game = Minecraft.getInstance();
            return game == null || game.level == null ? null : game.level.registryAccess();
        };
        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override
            public ResourceLocation getFabricId() { return new ResourceLocation("industrialnexus", "gui_sprites"); }

            @Override
            public void onResourceManagerReload(ResourceManager resources) { GuiSprites.reload(); }
        });
    }
}
