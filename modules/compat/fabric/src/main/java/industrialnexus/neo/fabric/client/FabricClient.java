package industrialnexus.neo.fabric.client;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import industrialnexus.neo.ext.client.ClientHooks;
import industrialnexus.neo.fabric.ConfigPayload;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.fml.event.lifecycle.FMLClientSetupEvent;
import industrialnexus.neo.neoforge.client.event.*;
import industrialnexus.neo.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import industrialnexus.neo.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.common.NeoForgeMod;
import industrialnexus.neo.neoforge.event.entity.player.ItemTooltipEvent;
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import industrialnexus.neo.platform.Platform;
import industrialnexus.neo.platform.Services;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        industrialnexus.neo.neoforge.common.util.LogicalSidedProvider.setClient(net.minecraft.client.Minecraft::getInstance);
        RegisterClientExtensionsEvent.FLUIDS.put(NeoForgeMod.MILK_TYPE.get(), ClientHooks.MILK);
        ModLoader.post(new RegisterClientExtensionsEvent());
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            var type = fluid.getFluidType();
            type.initializeClient(look -> RegisterClientExtensionsEvent.FLUIDS.put(type, look));
            var look = RegisterClientExtensionsEvent.FLUIDS.get(type);
            if (look != null) FluidRenderHandlerRegistry.INSTANCE.register(fluid, new Look(look));
        }
        RegisterClientExtensionsEvent.ITEMS.forEach((item, look) -> BuiltinItemRendererRegistry.INSTANCE.register(item, look.getCustomRenderer()::renderByItem));
        ModLoader.post(new RegisterKeyMappingsEvent(KeyBindingHelper::registerKeyBinding));
        ModLoader.post(new RegisterMenuScreensEvent(net.minecraft.client.gui.screens.MenuScreens.SCREENS));
        ModLoader.post(new EntityRenderersEvent.RegisterLayerDefinitions((layer, definition) -> EntityModelLayerRegistry.registerModelLayer(layer, definition::get)));
        ModLoader.post(new EntityRenderersEvent.RegisterRenderers());
        for (Platform.ModInfo mod : Services.PLATFORM.mods()) if (mod.nexus()) mod.roots().forEach(root -> layers(mod.id(), root));
        events();
        // The game object is only complete now; its first resource reload still waits for this thread.
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            ModLoader.post(new RegisterColorHandlersEvent.Block(client.getBlockColors()));
            ModLoader.post(new RegisterColorHandlersEvent.Item(client.itemColors, client.getBlockColors()));
            ModLoader.post(new FMLClientSetupEvent());
        });
    }

    /** NeoForge lets a fluid name its textures and its tint. */
    private static final class Look implements FluidRenderHandler {
        private final IClientFluidTypeExtensions look;
        private TextureAtlasSprite[] sprites = new TextureAtlasSprite[0];
        private Look(IClientFluidTypeExtensions look) { this.look = look; }
        @Override
        public TextureAtlasSprite[] getFluidSprites(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos, FluidState state) { return sprites; }
        @Override
        public void reloadTextures(TextureAtlas atlas) {
            ResourceLocation overlay = look.getOverlayTexture();
            sprites = overlay == null ? new TextureAtlasSprite[]{atlas.getSprite(look.getStillTexture()), atlas.getSprite(look.getFlowingTexture())}
                    : new TextureAtlasSprite[]{atlas.getSprite(look.getStillTexture()), atlas.getSprite(look.getFlowingTexture()), atlas.getSprite(overlay)};
        }
        @Override
        public int getFluidColor(@Nullable BlockAndTintGetter level, @Nullable BlockPos pos, FluidState state) { return level == null || pos == null ? look.getTintColor() : look.getTintColor(state, level, pos); }
    }

    /** On NeoForge a model file may name its render type; here the block has one. */
    private static void layers(String namespace, Path root) {
        Path assets = root.resolve("assets");
        if (!Files.isDirectory(assets.resolve(namespace).resolve("blockstates"))) return;
        try (var files = Files.list(assets.resolve(namespace).resolve("blockstates"))) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".json")).sorted()::iterator) {
                String name = file.getFileName().toString();
                Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath(namespace, name.substring(0, name.length() - 5)));
                RenderType type = block == Blocks.AIR ? null : type(assets, JsonParser.parseString(Files.readString(file)));
                if (type != null) BlockRenderLayerMap.INSTANCE.putBlock(block, type);
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static @Nullable RenderType type(Path assets, JsonElement state) throws IOException {
        if (state.isJsonArray()) {
            for (JsonElement e : state.getAsJsonArray()) if (type(assets, e) instanceof RenderType type) return type;
        } else if (state.isJsonObject()) for (var entry : state.getAsJsonObject().entrySet()) {
            RenderType type = entry.getKey().equals("model") && entry.getValue().isJsonPrimitive() ? model(assets, entry.getValue().getAsString()) : type(assets, entry.getValue());
            if (type != null) return type;
        }
        return null;
    }

    private static @Nullable RenderType model(Path assets, String name) throws IOException {
        ResourceLocation id = ResourceLocation.parse(name);
        Path file = assets.resolve(id.getNamespace()).resolve("models").resolve(id.getPath() + ".json");
        if (!Files.exists(file)) return null;
        JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        if (!json.has("render_type")) return json.has("parent") ? model(assets, json.get("parent").getAsString()) : null;
        return switch (ResourceLocation.parse(json.get("render_type").getAsString()).getPath()) {
            case "cutout" -> RenderType.cutout();
            case "cutout_mipped", "cutout_mipped_all" -> RenderType.cutoutMipped();
            case "translucent" -> RenderType.translucent();
            case "tripwire" -> RenderType.tripwire();
            default -> null;
        };
    }

    private static void events() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Pre()));
        ClientTickEvents.END_CLIENT_TICK.register(client -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()));
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> NeoForge.EVENT_BUS.post(new ItemTooltipEvent(stack, Minecraft.getInstance().player, lines, flag, context)));
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            List<AbstractWidget> widgets = Screens.getButtons(screen);
            NeoForge.EVENT_BUS.post(new ScreenEvent.Init.Post(screen, new ArrayList<>(widgets), added -> { if (added instanceof AbstractWidget widget) widgets.add(widget); }, removed -> { if (removed instanceof AbstractWidget widget) widgets.remove(widget); }));
        });
        ClientConfigurationNetworking.registerGlobalReceiver(ConfigPayload.TYPE, (payload, context) -> { if (ServerLifecycleHooks.getCurrentServer() == null) payload.files().forEach(ModConfig::acceptRemote); });
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> client.execute(() -> {
            NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut(client.gameMode, client.player, listener.getConnection()));
            if (ServerLifecycleHooks.getCurrentServer() == null) ModConfig.unloadAll(ModConfig.Type.SERVER);
        }));
    }
}
