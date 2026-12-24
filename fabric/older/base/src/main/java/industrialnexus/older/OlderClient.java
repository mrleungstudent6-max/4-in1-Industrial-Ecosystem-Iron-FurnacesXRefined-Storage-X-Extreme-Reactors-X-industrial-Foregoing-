package industrialnexus.older;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.client.ClientSpriteRegistryCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.inventory.InventoryMenu;

public final class OlderClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Older.registries = () -> {
            RegistryAccess there = OlderMain.registries();
            var level = Minecraft.getInstance() == null ? null : Minecraft.getInstance().level;
            return there == null && level != null ? level.registryAccess() : there;
        };
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> ScreenEvents.afterRender(screen).register((shown, pose, x, y, tick) -> Tooltips.show(pose, x, y)));
        ClientSpriteRegistryCallback.event(InventoryMenu.BLOCK_ATLAS).register((atlas, sprites) -> Sprites.all(Minecraft.getInstance().getResourceManager()).forEach(sprites::register));
    }
}
