package industrialnexus.neo.fabric;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import industrialnexus.neo.ext.BlockHooks;
import industrialnexus.neo.fml.ModList;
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
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import industrialnexus.neo.platform.Platform;
import industrialnexus.neo.platform.Services;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.PlayerPickItemEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.levelgen.GenerationStep;

/** Starts the bundled mods and passes the events of Fabric on to them. */
public final class FabricMain implements ModInitializer {
    @Override
    public void onInitialize() {
        net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditions.register(TagEmpty.TYPE);
        ModLoader.load();
        // Clients show recipes in recipe viewers, so they need those of the bundled mods.
        Set<String> modules = Services.PLATFORM.mods().stream().filter(Platform.ModInfo::nexus).map(Platform.ModInfo::id).collect(Collectors.toSet());
        BuiltInRegistries.RECIPE_SERIALIZER.entrySet().stream().filter(e -> modules.contains(e.getKey().identifier().getNamespace())).forEach(e -> RecipeSynchronization.synchronizeRecipeSerializer(e.getValue()));
        // Industrial Foregoing reads crafting and smelting recipes on the client as well.
        for (String vanilla : new String[]{"crafting_shaped", "crafting_shapeless", "smelting"}) RecipeSynchronization.synchronizeRecipeSerializer(BuiltInRegistries.RECIPE_SERIALIZER.getValue(Identifier.withDefaultNamespace(vanilla)));
        // Industrial Foregoing reads crafting and smelting recipes on the client as well.
        for (String vanilla : new String[]{"crafting_shaped", "crafting_shapeless", "smelting"}) RecipeSynchronization.synchronizeRecipeSerializer(BuiltInRegistries.RECIPE_SERIALIZER.getValue(Identifier.withDefaultNamespace(vanilla)));
        // Industrial Foregoing reads crafting and smelting recipes on the client as well.
        for (String vanilla : new String[]{"crafting_shaped", "crafting_shapeless", "smelting"}) RecipeSynchronization.synchronizeRecipeSerializer(BuiltInRegistries.RECIPE_SERIALIZER.getValue(Identifier.withDefaultNamespace(vanilla)));
        world();
        players();
        server();
        for (Platform.ModInfo mod : Services.PLATFORM.mods()) if (mod.nexus()) mod.roots().forEach(FabricMain::biomes);
    }

    private static InteractionResult stopped(InteractionResult result) { return result == InteractionResult.PASS ? InteractionResult.FAIL : result; }

    private static void world() {
        ServerTickEvents.START_SERVER_TICK.register(server -> NeoForge.EVENT_BUS.post(new ServerTickEvent.Pre(() -> true, server)));
        ServerTickEvents.END_SERVER_TICK.register(server -> NeoForge.EVENT_BUS.post(new ServerTickEvent.Post(() -> true, server)));
        ServerTickEvents.START_LEVEL_TICK.register(level -> NeoForge.EVENT_BUS.post(new LevelTickEvent.Pre(() -> true, level)));
        ServerTickEvents.END_LEVEL_TICK.register(level -> NeoForge.EVENT_BUS.post(new LevelTickEvent.Post(() -> true, level)));
        ServerLevelEvents.UNLOAD.register((server, level) -> NeoForge.EVENT_BUS.post(new LevelEvent.Unload(level)));
        CommonLifecycleEvents.TAGS_LOADED.register((registries, client) -> NeoForge.EVENT_BUS.post(client ? new TagsUpdatedEvent.ClientPacketReceived(registries, ServerLifecycleHooks.getCurrentServer() != null) : new TagsUpdatedEvent.ServerDataLoad(null, registries)));
        CommandRegistrationCallback.EVENT.register((dispatcher, context, environment) -> NeoForge.EVENT_BUS.post(new RegisterCommandsEvent(dispatcher, environment, context)));
        CreativeModeTabEvents.MODIFY_OUTPUT_ALL.register((tab, output) -> BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).ifPresent(key -> ModLoader.post(new BuildCreativeModeTabContentsEvent(key, output.getContext(), output))));
    }

    private static void players() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, entity) -> !NeoForge.EVENT_BUS.post(new BreakBlockEvent(level, pos, state, player)).isCanceled());
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, hand, hit.getBlockPos(), hit));
            return event.isCanceled() ? stopped(event.getCancellationResult()) : InteractionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (player.isSpectator()) return InteractionResult.PASS;
            var event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(player, hand, entity, hit == null ? entity.position() : hit.getLocation()));
            return event.isCanceled() ? stopped(event.getCancellationResult()) : InteractionResult.PASS;
        });
        PlayerPickItemEvents.BLOCK.register((player, pos, state, data) -> BlockHooks.PICK.in(state.getBlock()) ? state.getBlock().getCloneItemStack(player.level(), pos, state, data, player) : null);
        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) -> NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(listener.player)));
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(player.level().getServer().getPlayerList(), player)));
    }

    private static void server() {
        PayloadTypeRegistry.clientboundConfiguration().registerLarge(ConfigPayload.TYPE, ConfigPayload.CODEC, 1 << 20);
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            ServerLifecycleHooks.setCurrentServer(server);
            ModConfig.loadAll(ModConfig.Type.SYNCED);
            NeoForge.EVENT_BUS.post(new ServerStartingEvent(server));
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            NeoForge.EVENT_BUS.post(new ServerStoppedEvent(server));
            ServerLifecycleHooks.setCurrentServer(null);
            ModConfig.unloadAll(ModConfig.Type.SYNCED);
        });
        ServerConfigurationConnectionEvents.CONFIGURE.register((listener, server) -> {
            if (!ServerConfigurationNetworking.canSend(listener, ConfigPayload.TYPE)) return;
            Map<String, String> files = new LinkedHashMap<>();
            for (ModConfig config : ModConfig.all()) if (config.getType() == ModConfig.Type.SYNCED && config.getLoadedConfig() != null) files.put(config.getFileName(), config.write());
            if (!files.isEmpty()) ServerConfigurationNetworking.send(listener, new ConfigPayload(files));
        });
    }

    /** The files with which NeoForge adds ores to biomes are read here. */
    private static void biomes(Path root) {
        Path data = root.resolve("data");
        if (!Files.isDirectory(data)) return;
        try (var files = Files.walk(data)) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().replace('\\', '/').contains("/neoforge/biome_modifier/") && f.toString().endsWith(".json")).sorted()::iterator) {
                JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
                if (!json.get("type").getAsString().equals("neoforge:add_features")) throw new IllegalStateException("Unknown biome modifier " + file);
                BiomeModifications.addFeature(BiomeSelectors.tag(TagKey.create(Registries.BIOME, Identifier.parse(json.get("biomes").getAsString().substring(1)))),
                        GenerationStep.Decoration.valueOf(json.get("step").getAsString().toUpperCase(Locale.ROOT)),
                        ResourceKey.create(Registries.PLACED_FEATURE, Identifier.parse(json.get("features").getAsString())));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
