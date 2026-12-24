package industrialnexus.neo.forge.client;

import industrialnexus.back.Back;
import industrialnexus.back.GuiSprites;
import industrialnexus.back.Item$TooltipContext;
import industrialnexus.back.PlayerSkin$Model;
import industrialnexus.neo.ext.IBlockEntityRendererExt;
import industrialnexus.neo.ext.IFluidExt;
import industrialnexus.neo.ext.Overrides;
import industrialnexus.neo.ext.client.ClientHooks;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.fml.event.lifecycle.FMLClientSetupEvent;
import industrialnexus.neo.platform.Services;
import industrialnexus.oldest.IGeometryLoader;
import industrialnexus.neo.neoforge.client.event.ClientPlayerNetworkEvent;
import industrialnexus.neo.neoforge.client.event.ClientTickEvent;
import industrialnexus.neo.neoforge.client.event.EntityRenderersEvent;
import industrialnexus.neo.neoforge.client.event.InputEvent;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import industrialnexus.neo.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import industrialnexus.neo.neoforge.client.event.RegisterColorHandlersEvent;
import industrialnexus.neo.neoforge.client.event.RegisterKeyMappingsEvent;
import industrialnexus.neo.neoforge.client.event.RegisterMenuScreensEvent;
import industrialnexus.neo.neoforge.client.event.ScreenEvent;
import industrialnexus.neo.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.common.NeoForgeMod;
import industrialnexus.neo.neoforge.common.util.LogicalSidedProvider;
import industrialnexus.neo.neoforge.event.entity.player.ItemTooltipEvent;
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import industrialnexus.older.BuiltInRegistries;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.client.ClientRegistry;
import net.minecraftforge.client.model.ForgeModelBakery;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.jetbrains.annotations.Nullable;

import static industrialnexus.neo.forge.ForgeMain.on;

public final class ForgeClient {
    private static final Overrides BOUNDS = new Overrides(IBlockEntityRendererExt.class, "getRenderBoundingBox", BlockEntity.class);

    private static final Set<ModelResourceLocation> ADDITIONAL = new LinkedHashSet<>();

    private ForgeClient() {}

    private static ResourceLocation plain(ModelResourceLocation id) { return new ResourceLocation(id.getNamespace(), id.getPath()); }

    public static @Nullable Player player() { return Minecraft.getInstance().player; }

    /** What the renderer of a bundled mod says, or null if it says nothing. */
    @SuppressWarnings("unchecked")
    public static @Nullable AABB bounds(BlockEntity entity) {
        var renderer = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(entity);
        return renderer != null && BOUNDS.in(renderer) ? ((IBlockEntityRendererExt<BlockEntity>) renderer).getRenderBoundingBox(entity) : null;
    }

    /** Listens to what Forge asks while the game starts, and to what happens later. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void init(IEventBus bus) {
        LogicalSidedProvider.setClient(Minecraft::getInstance);
        Back.client = () -> {
            Minecraft game = Minecraft.getInstance();
            return game == null || game.level == null ? null : game.level.registryAccess();
        };
        on(bus, net.minecraftforge.client.event.RegisterClientReloadListenersEvent.class, e -> e.registerReloadListener((ResourceManagerReloadListener) resources -> GuiSprites.reload()));
        on(bus, net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent.class, event -> event.enqueueWork(() -> {
            ModLoader.post(new RegisterKeyMappingsEvent(ClientRegistry::registerKeyBinding));
            ModLoader.post(new RegisterClientTooltipComponentFactoriesEvent());
        }));
        on(bus, net.minecraftforge.client.event.ColorHandlerEvent.Block.class, e -> {
            Colors.apply(e.getBlockColors());
            ModLoader.post(new RegisterColorHandlersEvent.Block(e.getBlockColors()));
        });
        on(bus, net.minecraftforge.client.event.ColorHandlerEvent.Item.class, e -> {
            Colors.apply(e.getItemColors());
            ModLoader.post(new RegisterColorHandlersEvent.Item(e.getItemColors(), e.getBlockColors()));
        });
        on(bus, net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions.class, e -> ModLoader.post(new EntityRenderersEvent.RegisterLayerDefinitions(e::registerLayerDefinition)));
        on(bus, net.minecraftforge.client.event.EntityRenderersEvent.AddLayers.class, e -> {
            Map<PlayerSkin$Model, EntityRenderer<? extends Player>> skins = new EnumMap<>(PlayerSkin$Model.class);
            for (PlayerSkin$Model model : PlayerSkin$Model.values()) if (e.getSkins().contains(model.id())) skins.put(model, e.getSkin(model.id()));
            var context = industrialnexus.older.of.EntityRenderersEvent$AddLayers_.getContext(e);
            ModLoader.post(new EntityRenderersEvent.AddLayers(context.getEntityRenderDispatcher().renderers, skins, context));
        });
        on(bus, net.minecraftforge.client.event.ModelRegistryEvent.class, e -> {
            Map<ResourceLocation, IGeometryLoader<?>> loaders = new HashMap<>();
            ModLoader.post(new ModelEvent.RegisterGeometryLoaders(loaders));
            loaders.forEach((id, loader) -> ModelLoaderRegistry.registerLoader(id, new IGeometryLoader.Old(loader)));
            ADDITIONAL.clear();
            ModLoader.post(new ModelEvent.RegisterAdditional((Set) ADDITIONAL));
            // For a name with a variant the game looks for the states of a block.
            ADDITIONAL.forEach(id -> ForgeModelBakery.addSpecialModel(plain(id)));
        });
        on(bus, net.minecraftforge.client.event.ModelBakeEvent.class, e -> {
            // Other mods also have models here whose names say no variant, and which are not of the kind that listeners expect.
            Map<ResourceLocation, BakedModel> named = new HashMap<>(), all = e.getModelRegistry();
            all.forEach((id, model) -> { if (id instanceof ModelResourceLocation) named.put(id, model); });
            for (ModelResourceLocation id : ADDITIONAL) if (all.containsKey(plain(id))) named.put(id, all.get(plain(id)));
            ModLoader.post(new ModelEvent.ModifyBakingResult((Map) named));
            all.putAll(named);
            ModLoader.post(new ModelEvent.BakingCompleted(e.getModelManager(), (Map) all, e.getModelLoader()));
        });
        game();
    }

    private static void game() {
        on(TickEvent.ClientTickEvent.class, e -> NeoForge.EVENT_BUS.post(e.phase == TickEvent.Phase.START ? new ClientTickEvent.Pre() : new ClientTickEvent.Post()));
        on(net.minecraftforge.event.entity.player.ItemTooltipEvent.class, e -> NeoForge.EVENT_BUS.post(new ItemTooltipEvent(e.getItemStack(), e.getPlayer(), e.getToolTip(), e.getFlags(), Item$TooltipContext.of(Minecraft.getInstance().level))));
        on(net.minecraftforge.client.event.ScreenEvent.InitScreenEvent.Post.class, e -> NeoForge.EVENT_BUS.post(new ScreenEvent.Init.Post(e.getScreen(), new ArrayList<>(e.getListenersList()), e::addListener, e::removeListener)));
        on(net.minecraftforge.client.event.InputEvent.KeyInputEvent.class, e -> NeoForge.EVENT_BUS.post(new InputEvent.Key()));
        on(net.minecraftforge.client.event.InputEvent.RawMouseEvent.class, e -> NeoForge.EVENT_BUS.post(new InputEvent.MouseButton.Pre()));
        on(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggedInEvent.class, e -> NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingIn(e.getMultiPlayerGameMode(), e.getPlayer(), e.getConnection())));
        on(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggedOutEvent.class, e -> {
            NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut(e.getMultiPlayerGameMode(), e.getPlayer(), e.getConnection()));
            if (ServerLifecycleHooks.getCurrentServer() == null) ModConfig.unloadAll(ModConfig.Type.SERVER);
        });
    }

    public static void register() {
        RegisterClientExtensionsEvent.FLUIDS.put(NeoForgeMod.MILK_TYPE.get(), ClientHooks.MILK);
        ModLoader.post(new RegisterClientExtensionsEvent());
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            var type = ((IFluidExt) fluid).nexusFluidType();
            type.initializeClient(look -> RegisterClientExtensionsEvent.FLUIDS.put(type, look));
        }
        RegisterClientExtensionsEvent.ITEMS.forEach((item, look) -> Looks.ITEMS.put(item, Looks.forge(look)));
    }

    public static void setup() {
        for (var mod : Services.PLATFORM.mods()) if (mod.nexus()) for (Path root : mod.roots()) layers(mod.id(), root);
        ModLoader.post(new RegisterMenuScreensEvent(MenuScreens.SCREENS));
        ModLoader.post(new EntityRenderersEvent.RegisterRenderers());
        ModLoader.post(new FMLClientSetupEvent());
    }

    /** In newer versions a model file may name its render type; here the block has one. */
    private static void layers(String namespace, Path root) {
        Path assets = root.resolve("assets");
        if (!Files.isDirectory(assets.resolve(namespace).resolve("blockstates"))) return;
        try (var files = Files.list(assets.resolve(namespace).resolve("blockstates"))) {
            for (Path file : (Iterable<Path>) files.filter(f -> f.toString().endsWith(".json")).sorted()::iterator) {
                String name = file.getFileName().toString();
                Block block = BuiltInRegistries.BLOCK.get(new ResourceLocation(namespace, name.substring(0, name.length() - 5)));
                RenderType type = block == Blocks.AIR ? null : type(assets, JsonParser.parseString(Files.readString(file)));
                if (type != null) ItemBlockRenderTypes.setRenderLayer(block, type);
            }
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    private static @Nullable RenderType type(Path assets, JsonElement state) throws IOException {
        if (state.isJsonArray()) {
            for (JsonElement e : state.getAsJsonArray()) {
                RenderType type = type(assets, e);
                if (type != null) return type;
            }
        } else if (state.isJsonObject()) for (var entry : state.getAsJsonObject().entrySet()) {
            RenderType type = entry.getKey().equals("model") && entry.getValue().isJsonPrimitive() ? model(assets, entry.getValue().getAsString()) : type(assets, entry.getValue());
            if (type != null) return type;
        }
        return null;
    }

    private static @Nullable RenderType model(Path assets, String name) throws IOException {
        ResourceLocation id = new ResourceLocation(name);
        Path file = assets.resolve(id.getNamespace()).resolve("models").resolve(id.getPath() + ".json");
        if (!Files.exists(file)) return null;
        JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
        if (!json.has("render_type")) return json.has("parent") ? model(assets, json.get("parent").getAsString()) : null;
        return switch (new ResourceLocation(json.get("render_type").getAsString()).getPath()) {
            case "cutout" -> RenderType.cutout();
            case "cutout_mipped", "cutout_mipped_all" -> RenderType.cutoutMipped();
            case "translucent" -> RenderType.translucent();
            case "tripwire" -> RenderType.tripwire();
            default -> null;
        };
    }
}
