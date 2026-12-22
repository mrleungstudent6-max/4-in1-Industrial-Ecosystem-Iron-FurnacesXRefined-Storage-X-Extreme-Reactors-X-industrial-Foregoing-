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
import industrialnexus.neo.neoforge.event.level.block.BreakBlockEvent;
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
import net.minecraft.resources.Identifier;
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
        var bus = context.getModBusGroup();
        ModLoader.construct();
        RegisterEvent.getBus(bus).addListener(this::register);
        world();
        players();
        server();
        if (Services.PLATFORM.isClient()) {
            industrialnexus.neo.forge.client.ForgeClient.init();
            // Forge sets mods up while the resources already load, but the models need what the bundled mods set up. This event comes just before.
            AddPackFindersEvent.BUS.addListener(event -> {
                if (event.getPackType() != PackType.CLIENT_RESOURCES || ready) return;
                ready = true;
                setup();
                industrialnexus.neo.forge.client.ForgeClient.setup();
            });
        } else {
            FMLCommonSetupEvent.getBus(bus).addListener(event -> event.enqueueWork(ForgeMain::setup));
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
                var forge = RegistryManager.ACTIVE.getRegistry(registry.key().identifier());
                if (forge != null) forge.unfreeze();
            }
            ModLoader.registerAll();
            if (Services.PLATFORM.isClient()) industrialnexus.neo.forge.client.ForgeClient.register();
        }
        if (event.getRegistryKey().equals(ForgeRegistries.Keys.FLUID_TYPES)) FluidTypes.register();
    }

    private static void world() {
        TickEvent.ServerTickEvent.Pre.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(e.haveTimeSupplier(), e.server())); });
        TickEvent.ServerTickEvent.Post.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(e.haveTimeSupplier(), e.server())); });
        TickEvent.LevelTickEvent.Pre.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new LevelTickEvent.Pre(e.haveTimeSupplier(), e.level())); });
        TickEvent.LevelTickEvent.Post.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(e.haveTimeSupplier(), e.level())); });
        net.minecraftforge.event.level.LevelEvent.Unload.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new LevelEvent.Unload(e.getLevel())); });
        net.minecraftforge.event.TagsUpdatedEvent.BUS.addListener(e -> {
            NeoForge.EVENT_BUS.post(e.getUpdateCause() == net.minecraftforge.event.TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED
                    ? new TagsUpdatedEvent.ClientPacketReceived(e.getRegistryAccess(), ServerLifecycleHooks.getCurrentServer() != null) : new TagsUpdatedEvent.ServerDataLoad(null, e.getRegistryAccess()));
        });
        net.minecraftforge.event.RegisterCommandsEvent.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(e.getDispatcher(), e.getCommandSelection(), e.getBuildContext())); });
        net.minecraftforge.event.BuildCreativeModeTabContentsEvent.BUS.addListener(e -> { ModLoader.post(new BuildCreativeModeTabContentsEvent(e.getTabKey(), e.getParameters(), e)); });
    }

    private static InteractionResult stopped(InteractionResult result) { return result == InteractionResult.PASS ? InteractionResult.FAIL : result; }

    private static void players() {
        BlockEvent.BreakEvent.BUS.addListener(e -> e.getLevel() instanceof Level level && NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, e.getPos(), e.getState(), e.getPlayer())).isCanceled());
        net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock.BUS.addListener(e -> {
            var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(e.getEntity(), e.getHand(), e.getPos(), e.getHitVec()));
            if (event.isCanceled()) e.setCancellationResult(stopped(event.getCancellationResult()));
            return event.isCanceled();
        });
        net.minecraftforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific.BUS.addListener(e -> {
            var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(e.getEntity(), e.getHand(), e.getTarget(), e.getTarget().position().add(e.getLocalPos())));
            if (event.isCanceled()) e.setCancellationResult(stopped(event.getCancellationResult()));
            return event.isCanceled();
        });
        net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(e.getEntity())); });
        net.minecraftforge.event.OnDatapackSyncEvent.BUS.addListener(e -> {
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
        for (var entry : BuiltInRegistries.RECIPE_TYPE.entrySet()) if (modules.contains(entry.getKey().identifier().getNamespace())) types.add(entry.getValue());
        List<RecipeHolder<?>> recipes = server.getRecipeManager().getRecipes().stream().filter(r -> types.contains(r.value().getType())).<RecipeHolder<?>>map(r -> r).toList();
        Map<String, String> files = new LinkedHashMap<>();
        for (ModConfig config : ModConfig.all()) if (config.getType() == ModConfig.Type.SYNCED && config.getLoadedConfig() != null) files.put(config.getFileName(), config.write());
        for (ServerPlayer player : players) {
            if (joined && !files.isEmpty()) PacketDistributor.sendToPlayer(player, new SyncPayloads.Config(files));
            PacketDistributor.sendToPlayer(player, new SyncPayloads.Recipes(recipes));
        }
    }

    private static void server() {
        ServerAboutToStartEvent.BUS.addListener(e -> {
            ServerLifecycleHooks.setCurrentServer(e.getServer());
            ModConfig.loadAll(ModConfig.Type.SYNCED);
        });
        net.minecraftforge.event.server.ServerStartingEvent.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new ServerStartingEvent(e.getServer())); });
        net.minecraftforge.event.server.ServerStoppedEvent.BUS.addListener(e -> {
            NeoForge.EVENT_BUS.post(new ServerStoppedEvent(e.getServer()));
            ServerLifecycleHooks.setCurrentServer(null);
            ModConfig.unloadAll(ModConfig.Type.SYNCED);
        });
    }
}
