package industrialnexus.older;

import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

/** Started by the compatibility layer. */
public final class OlderClient {
    private OlderClient() {}

    public static void init(IEventBus bus) {
        Older.registries = () -> {
            RegistryAccess there = OlderMain.registries();
            var level = Minecraft.getInstance() == null ? null : Minecraft.getInstance().level;
            return there == null && level != null ? level.registryAccess() : there;
        };
        MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, ScreenEvent.DrawScreenEvent.Post.class, event -> Tooltips.show(event.getPoseStack(), event.getMouseX(), event.getMouseY()));
        bus.addListener(EventPriority.NORMAL, false, TextureStitchEvent.Pre.class, event -> {
            if (event.getAtlas().location().equals(InventoryMenu.BLOCK_ATLAS)) Sprites.all(Minecraft.getInstance().getResourceManager()).forEach(event::addSprite);
        });
    }
}
