package industrialnexus.neo.forge.client;

import static industrialnexus.neo.forge.ForgeMain.on;

import industrialnexus.neo.ext.client.ClientHooks;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.fml.event.lifecycle.FMLClientSetupEvent;
import industrialnexus.neo.forge.SyncPayloads;
import industrialnexus.neo.neoforge.client.event.ClientPlayerNetworkEvent;
import industrialnexus.neo.neoforge.client.event.ClientTickEvent;
import industrialnexus.neo.neoforge.client.event.EntityRenderersEvent;
import industrialnexus.neo.neoforge.client.event.InputEvent;
import industrialnexus.neo.neoforge.client.event.RecipesReceivedEvent;
import industrialnexus.neo.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import industrialnexus.neo.neoforge.client.event.RegisterColorHandlersEvent;
import industrialnexus.neo.neoforge.client.event.RegisterKeyMappingsEvent;
import industrialnexus.neo.neoforge.client.event.ScreenEvent;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.entity.player.ItemTooltipEvent;
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.event.TickEvent;
import org.jspecify.annotations.Nullable;

public final class ForgeClient {
    private ForgeClient() {}

    public static @Nullable Player player() { return Minecraft.getInstance().player; }

    public static net.minecraft.util.thread.BlockableEventLoop<?> messages() { return Minecraft.getInstance(); }

    /** Listens to what Forge asks while the game starts, and to what happens later. */
    public static void init(net.minecraftforge.eventbus.api.IEventBus bus) {
        on(bus, net.minecraftforge.client.event.RegisterKeyMappingsEvent.class, e -> { ModLoader.post(new RegisterKeyMappingsEvent(e::register)); });
        on(bus, net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent.class, e -> { ModLoader.post(new RegisterClientTooltipComponentFactoriesEvent(e)); });
        on(bus, net.minecraftforge.client.event.RegisterColorHandlersEvent.Block.class, e -> { ModLoader.post(new RegisterColorHandlersEvent.Block(e::register)); });
        on(bus, net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions.class, e -> { ModLoader.post(new EntityRenderersEvent.RegisterLayerDefinitions(e::registerLayerDefinition)); });
        on(TickEvent.ClientTickEvent.Pre.class, e -> { NeoForge.EVENT_BUS.post(new ClientTickEvent.Pre()); });
        on(TickEvent.ClientTickEvent.Post.class, e -> { NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()); });
        on(net.minecraftforge.event.entity.player.ItemTooltipEvent.class, e -> { NeoForge.EVENT_BUS.post(new ItemTooltipEvent(e.getItemStack(), e.getEntity(), e.getToolTip(), e.getFlags(), Item.TooltipContext.of(Minecraft.getInstance().level))); });
        on(net.minecraftforge.client.event.ScreenEvent.Init.Post.class, e -> { NeoForge.EVENT_BUS.post(new ScreenEvent.Init.Post(e.getScreen(), new ArrayList<>(e.getListenersList()), e::addListener, e::removeListener)); });
        on(net.minecraftforge.client.event.InputEvent.Key.class, e -> { NeoForge.EVENT_BUS.post(new InputEvent.Key()); });
        on(net.minecraftforge.client.event.InputEvent.MouseButton.Pre.class, e -> {
            NeoForge.EVENT_BUS.post(new InputEvent.MouseButton.Pre());
        });
        on(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut.class, e -> {
            NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut(e.getMultiPlayerGameMode(), e.getPlayer(), e.getConnection()));
            if (ServerLifecycleHooks.getCurrentServer() == null) ModConfig.unloadAll(ModConfig.Type.SERVER);
        });
    }

    public static void register() {
        ClientHooks.registerContent();
        ClientHooks.registerScreens();
        ModLoader.post(new EntityRenderersEvent.RegisterRenderers());
        ModLoader.post(new industrialnexus.neo.neoforge.client.event.RegisterBlockStateModels());
        ClientHooks.registerFluids();
    }

    public static void setup() {
        ModLoader.post(new FMLClientSetupEvent());
    }

    public static void receive(SyncPayloads.Recipes payload) {
        Set<RecipeType<?>> types = payload.recipes().stream().<RecipeType<?>>map(holder -> holder.value().getType()).collect(Collectors.toSet());
        NeoForge.EVENT_BUS.post(new RecipesReceivedEvent(types, ClientHooks.recipes(payload.recipes())));
    }
}
