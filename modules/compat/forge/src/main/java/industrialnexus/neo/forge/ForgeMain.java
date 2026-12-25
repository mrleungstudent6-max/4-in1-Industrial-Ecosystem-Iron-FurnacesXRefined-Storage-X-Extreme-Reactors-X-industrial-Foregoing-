package industrialnexus.neo.forge;

import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.BuildCreativeModeTabContentsEvent;
import industrialnexus.neo.neoforge.event.OnDatapackSyncEvent;
import industrialnexus.neo.neoforge.event.RegisterCommandsEvent;
import industrialnexus.neo.neoforge.event.TagsUpdatedEvent;
import industrialnexus.neo.neoforge.event.entity.player.PlayerEvent;
import industrialnexus.neo.neoforge.event.entity.player.PlayerInteractEvent;
import industrialnexus.neo.neoforge.event.level.LevelEvent;
import industrialnexus.neo.neoforge.event.server.ServerStartingEvent;
import industrialnexus.neo.neoforge.event.server.ServerStoppedEvent;
import industrialnexus.neo.neoforge.event.tick.LevelTickEvent;
import industrialnexus.neo.neoforge.event.tick.ServerTickEvent;
import industrialnexus.neo.neoforge.network.PacketDistributor;
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import industrialnexus.neo.platform.Platform;
import industrialnexus.neo.platform.Services;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.server.packs.PackType;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryManager;

@Mod("industrialnexus_compat")
public final class ForgeMain {
    private boolean registered, ready;

    public ForgeMain(FMLJavaModLoadingContext context) {
        var bus = context.getModEventBus();
        ModLoader.construct();
        on(bus, RegisterEvent.class, this::register);
        world(bus);
        players();
        server();
        if (Services.PLATFORM.isClient()) {
            industrialnexus.neo.forge.client.ForgeClient.init(bus);
            // Forge sets mods up while the resources already load, but the models need what the bundled mods set up. This event comes just before.
            on(bus, AddPackFindersEvent.class, event -> {
                if (event.getPackType() != PackType.CLIENT_RESOURCES || ready) return;
                ready = true;
                setup();
                industrialnexus.neo.forge.client.ForgeClient.setup();
            });
        } else {
            on(bus, FMLCommonSetupEvent.class, event -> event.enqueueWork(ForgeMain::setup));
        }
    }

    private static void setup() {
        Services.PLATFORM.registerPayload(SyncPayloads.Config.TYPE, SyncPayloads.Config.CODEC, null, (payload, c) -> { if (ServerLifecycleHooks.getCurrentServer() == null) payload.files().forEach(ModConfig::acceptRemote); });
        Services.PLATFORM.registerPayload(SyncPayloads.Recipes.TYPE, SyncPayloads.Recipes.CODEC, null, (payload, c) -> industrialnexus.neo.forge.client.ForgeClient.receive(payload));
        ModLoader.setup();
        Network.open();
    }

    /** The bundled mods expect their content to be registered in another order than Forge's, so all of it is done the first time. */
    private void register(RegisterEvent event) {
        if (!registered) {
            registered = true;
            for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
                var forge = RegistryManager.ACTIVE.getRegistry(registry.key().location());
                if (forge != null) forge.unfreeze();
            }
            ModLoader.registerAll();
            if (Services.PLATFORM.isClient()) industrialnexus.neo.forge.client.ForgeClient.register();
        }
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.FLUID_TYPES)) FluidTypes.register();
    }

    public static <T extends net.minecraftforge.eventbus.api.Event> void on(net.minecraftforge.eventbus.api.IEventBus bus, Class<T> type, java.util.function.Consumer<T> listener) {
        bus.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, false, type, listener);
    }

    public static <T extends net.minecraftforge.eventbus.api.Event> void on(Class<T> type, java.util.function.Consumer<T> listener) { on(net.minecraftforge.common.MinecraftForge.EVENT_BUS, type, listener); }

    private static void world(net.minecraftforge.eventbus.api.IEventBus bus) {
        on(TickEvent.ServerTickEvent.Pre.class, e -> { NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(e::haveTime, e.getServer())); });
        on(TickEvent.ServerTickEvent.Post.class, e -> { NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(e::haveTime, e.getServer())); });
        on(TickEvent.LevelTickEvent.Pre.class, e -> { NeoForge.EVENT_BUS.post(new LevelTickEvent.Pre(e::haveTime, e.level)); });
        on(TickEvent.LevelTickEvent.Post.class, e -> { NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(e::haveTime, e.level)); });
        on(net.minecraftforge.event.level.LevelEvent.Unload.class, e -> { NeoForge.EVENT_BUS.post(new LevelEvent.Unload(e.getLevel())); });
        on(net.minecraftforge.event.TagsUpdatedEvent.class, e -> {
            NeoForge.EVENT_BUS.post(new TagsUpdatedEvent(e.getRegistryAccess(), e.getUpdateCause() == net.minecraftforge.event.TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED, ServerLifecycleHooks.getCurrentServer() != null));
        });
        on(net.minecraftforge.event.RegisterCommandsEvent.class, e -> { NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(e.getDispatcher(), e.getCommandSelection(), e.getBuildContext())); });
        on(bus, net.minecraftforge.event.BuildCreativeModeTabContentsEvent.class, e -> { ModLoader.post(new BuildCreativeModeTabContentsEvent(e.getTabKey(), e.getParameters(), e)); });
    }

    private static InteractionResult stopped(InteractionResult result) { return result == InteractionResult.PASS ? InteractionResult.FAIL : result; }

    private static void players() {
        on(BlockEvent.BreakEvent.class, e -> { if (e.getLevel() instanceof Level level && NeoForge.EVENT_BUS.post(new industrialnexus.neo.neoforge.event.level.BlockEvent.BreakEvent(level, e.getPos(), e.getState(), e.getPlayer())).isCanceled()) e.setCanceled(true); });
        on(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock.class, e -> {
            var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(e.getEntity(), e.getHand(), e.getPos(), e.getHitVec()));
            if (event.isCanceled()) {
                e.setCancellationResult(stopped(event.getCancellationResult()));
                e.setCanceled(true);
            }
        });
        on(net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific.class, e -> {
            var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(e.getEntity(), e.getHand(), e.getTarget()));
            if (event.isCanceled()) {
                e.setCancellationResult(stopped(event.getCancellationResult()));
                e.setCanceled(true);
            }
        });
        on(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, e -> { NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(e.getEntity())); });
        on(net.minecraftforge.event.OnDatapackSyncEvent.class, e -> {
            OnDatapackSyncEvent event = NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(e.getPlayerList(), e.getPlayer()));
            sync(e.getPlayerList().getServer(), event.getRecipeTypesToSend(), e.getPlayers(), e.getPlayer() != null);
        });
    }

    /** Clients show recipes, so they need those of the bundled mods and those that these ask for. */
    private static void sync(MinecraftServer server, Set<RecipeType<?>> asked, List<ServerPlayer> players, boolean joined) {
        if (players.isEmpty()) return;
        Set<RecipeType<?>> types = new HashSet<>(asked);
        types.add(RecipeType.CRAFTING);
        types.add(RecipeType.SMELTING);
        Set<String> modules = Services.PLATFORM.mods().stream().filter(Platform.ModInfo::nexus).map(Platform.ModInfo::id).collect(Collectors.toSet());
        for (var entry : BuiltInRegistries.RECIPE_TYPE.entrySet()) if (modules.contains(entry.getKey().location().getNamespace())) types.add(entry.getValue());
        List<RecipeHolder<?>> recipes = server.getRecipeManager().getRecipes().stream().filter(r -> types.contains(r.value().getType())).<RecipeHolder<?>>map(r -> r).toList();
        Map<String, String> files = new LinkedHashMap<>();
        for (ModConfig config : ModConfig.all()) if (config.getType() == ModConfig.Type.SERVER && config.getLoadedConfig() != null) files.put(config.getFileName(), config.write());
        for (ServerPlayer player : players) {
            if (joined && !files.isEmpty()) PacketDistributor.sendToPlayer(player, new SyncPayloads.Config(files));
            PacketDistributor.sendToPlayer(player, new SyncPayloads.Recipes(recipes));
        }
    }

    private static void server() {
        on(ServerAboutToStartEvent.class, e -> {
            ServerLifecycleHooks.setCurrentServer(e.getServer());
            ModConfig.loadAll(ModConfig.Type.SERVER);
        });
        on(net.minecraftforge.event.server.ServerStartingEvent.class, e -> { NeoForge.EVENT_BUS.post(new ServerStartingEvent(e.getServer())); });
        on(net.minecraftforge.event.server.ServerStoppedEvent.class, e -> {
            NeoForge.EVENT_BUS.post(new ServerStoppedEvent(e.getServer()));
            ServerLifecycleHooks.setCurrentServer(null);
            ModConfig.unloadAll(ModConfig.Type.SERVER);
        });
    }
}
