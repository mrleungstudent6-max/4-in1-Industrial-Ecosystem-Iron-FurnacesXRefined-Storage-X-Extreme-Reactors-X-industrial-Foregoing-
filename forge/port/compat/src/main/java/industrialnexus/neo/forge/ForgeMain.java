package industrialnexus.neo.forge;

import industrialnexus.back.Back;
import industrialnexus.back.BackMain;
import industrialnexus.neo.ext.IEntityExt;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.BuildCreativeModeTabContentsEvent;
import industrialnexus.neo.neoforge.event.OnDatapackSyncEvent;
import industrialnexus.neo.neoforge.event.RegisterCommandsEvent;
import industrialnexus.neo.neoforge.event.TagsUpdatedEvent;
import industrialnexus.neo.neoforge.event.entity.player.PlayerEvent;
import industrialnexus.neo.neoforge.event.entity.player.PlayerInteractEvent;
import industrialnexus.neo.neoforge.event.level.BlockEvent;
import industrialnexus.neo.neoforge.event.level.LevelEvent;
import industrialnexus.neo.neoforge.event.server.ServerStartingEvent;
import industrialnexus.neo.neoforge.event.server.ServerStoppedEvent;
import industrialnexus.neo.neoforge.event.tick.LevelTickEvent;
import industrialnexus.neo.neoforge.event.tick.ServerTickEvent;
import industrialnexus.neo.neoforge.network.PacketDistributor;
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import industrialnexus.neo.platform.Services;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraftforge.registries.RegistryManager;

/** Starts the bundled mods and passes the events of Forge on to them. */
@Mod("industrialnexus_compat")
public final class ForgeMain {
    private static MinecraftServer started;
    private boolean registered, ready;

    public ForgeMain() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BackMain.init();
        ModLoader.construct();
        on(bus, RegisterEvent.class, this::register);
        on(bus, net.minecraftforge.event.BuildCreativeModeTabContentsEvent.class, e -> ModLoader.post(new BuildCreativeModeTabContentsEvent(e.getTabKey(), e.getParameters(), e)));
        world();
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

    public static <T extends Event> void on(IEventBus bus, Class<T> type, Consumer<T> listener) { bus.addListener(EventPriority.NORMAL, false, type, listener); }

    public static <T extends Event> void on(Class<T> type, Consumer<T> listener) { on(MinecraftForge.EVENT_BUS, type, listener); }

    private static void setup() {
        Services.PLATFORM.registerPayload(SyncPayloads.Config.TYPE, SyncPayloads.Config.CODEC, null, (payload, c) -> { if (ServerLifecycleHooks.getCurrentServer() == null) payload.files().forEach(ModConfig::acceptRemote); });
        Services.PLATFORM.registerPayload(SyncPayloads.Attachment.TYPE, SyncPayloads.Attachment.CODEC, null, (payload, context) -> {
            var entity = context.player().level().getEntity(payload.entity());
            if (entity != null) ((IEntityExt) entity).nexus$data().set(payload.kind(), payload.value());
        });
        ModLoader.setup();
        Network.open();
    }

    /** The bundled mods expect their content to be registered in another order than Forge's, so all of it is done the first time. */
    private void register(RegisterEvent event) {
        if (!registered) {
            registered = true;
            for (Registry<?> registry : BuiltInRegistries.REGISTRY) {
                var forge = RegistryManager.ACTIVE.getRegistry(registry.key().location());
                if (forge != null) {
                    forge.unfreeze();
                    unlock(registry);
                }
            }
            BackMain.register();
            ModLoader.registerAll();
            if (Services.PLATFORM.isClient()) industrialnexus.neo.forge.client.ForgeClient.register();
        }
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.FLUID_TYPES)) FluidTypes.register();
    }

    /** Before 47.4 the registries of the game stay locked for all that does not go through Forge's own methods. */
    private static void unlock(Registry<?> registry) {
        for (Class<?> type = registry.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var locked = type.getDeclaredField("locked");
                locked.setAccessible(true);
                locked.setBoolean(registry, false);
                return;
            } catch (NoSuchFieldException e) {
                // Then it is in the class above, if this one has a lock.
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    private static void world() {
        on(TickEvent.ServerTickEvent.class, e -> {
            if (e.phase == TickEvent.Phase.START) {
                starting(e.getServer());
                NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(e::haveTime, e.getServer()));
            } else NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(e::haveTime, e.getServer()));
        });
        on(TickEvent.LevelTickEvent.class, e -> NeoForge.EVENT_BUS.post(e.phase == TickEvent.Phase.START ? new LevelTickEvent.Pre(e::haveTime, e.level) : new LevelTickEvent.Post(e::haveTime, e.level)));
        on(net.minecraftforge.event.level.LevelEvent.Unload.class, e -> NeoForge.EVENT_BUS.post(new LevelEvent.Unload(e.getLevel())));
        on(net.minecraftforge.event.TagsUpdatedEvent.class, e -> {
            boolean client = e.getUpdateCause() == net.minecraftforge.event.TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED;
            NeoForge.EVENT_BUS.post(new TagsUpdatedEvent(e.getRegistryAccess(), client, client && ServerLifecycleHooks.getCurrentServer() != null));
        });
        on(net.minecraftforge.event.RegisterCommandsEvent.class, e -> NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(e.getDispatcher(), e.getCommandSelection(), e.getBuildContext())));
    }

    private static InteractionResult stopped(InteractionResult result) { return result == InteractionResult.PASS ? InteractionResult.FAIL : result; }

    private static void players() {
        on(net.minecraftforge.event.level.BlockEvent.BreakEvent.class, e -> {
            if (e.getLevel() instanceof Level level && NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, e.getPos(), e.getState(), e.getPlayer())).isCanceled()) e.setCanceled(true);
        });
        on(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock.class, e -> {
            var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(e.getEntity(), e.getHand(), e.getPos(), e.getHitVec()));
            if (!event.isCanceled()) return;
            e.setCancellationResult(stopped(event.getCancellationResult()));
            e.setCanceled(true);
        });
        on(net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteract.class, e -> {
            var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(e.getEntity(), e.getHand(), e.getTarget()));
            if (!event.isCanceled()) return;
            e.setCancellationResult(stopped(event.getCancellationResult()));
            e.setCanceled(true);
        });
        on(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, e -> NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(e.getEntity())));
        on(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.class, ForgeMain::sendOwn);
        on(net.minecraftforge.event.entity.player.PlayerEvent.PlayerRespawnEvent.class, ForgeMain::sendOwn);
        on(net.minecraftforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent.class, ForgeMain::sendOwn);
        on(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking.class, e -> { if (e.getEntity() instanceof ServerPlayer to) SyncPayloads.sendAll(e.getTarget(), to); });
        on(net.minecraftforge.event.OnDatapackSyncEvent.class, e -> {
            NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(e.getPlayerList(), e.getPlayer()));
            if (e.getPlayer() == null) return;
            Map<String, String> files = new LinkedHashMap<>();
            for (ModConfig config : ModConfig.all()) if (config.getType() == ModConfig.Type.SERVER && config.getLoadedConfig() != null) files.put(config.getFileName(), config.write());
            if (!files.isEmpty()) PacketDistributor.sendToPlayer(e.getPlayer(), new SyncPayloads.Config(files));
        });
    }

    private static void sendOwn(net.minecraftforge.event.entity.player.PlayerEvent event) { if (event.getEntity() instanceof ServerPlayer player) SyncPayloads.sendAll(player, player); }

    private static void aboutToStart(MinecraftServer server) {
        if (ServerLifecycleHooks.getCurrentServer() == server) return;
        ServerLifecycleHooks.setCurrentServer(server);
        Back.server = server;
        ModConfig.loadAll(ModConfig.Type.SERVER);
    }

    /** Also asked at every tick: with quick play the world starts before Forge sends events, so the ones for a starting server get lost. */
    private static void starting(MinecraftServer server) {
        if (started == server) return;
        aboutToStart(server);
        started = server;
        NeoForge.EVENT_BUS.post(new ServerStartingEvent(server));
    }

    private static void server() {
        on(ServerAboutToStartEvent.class, e -> aboutToStart(e.getServer()));
        on(net.minecraftforge.event.server.ServerStartingEvent.class, e -> starting(e.getServer()));
        on(net.minecraftforge.event.server.ServerStoppedEvent.class, e -> {
            NeoForge.EVENT_BUS.post(new ServerStoppedEvent(e.getServer()));
            ServerLifecycleHooks.setCurrentServer(null);
            Back.server = null;
            started = null;
            ModConfig.unloadAll(ModConfig.Type.SERVER);
        });
    }
}
