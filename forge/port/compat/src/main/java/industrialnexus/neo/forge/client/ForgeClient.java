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
import industrialnexus.neo.forge.mixin.GeometryLoadersAccessor;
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
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.entity.EntityRenderer;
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
        on(bus, net.minecraftforge.client.event.RegisterKeyMappingsEvent.class, e -> ModLoader.post(new RegisterKeyMappingsEvent(e::register)));
        on(bus, net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent.class, e -> ModLoader.post(new RegisterClientTooltipComponentFactoriesEvent(e)));
        on(bus, net.minecraftforge.client.event.RegisterColorHandlersEvent.Block.class, e -> {
            Colors.apply(e.getBlockColors());
            ModLoader.post(new RegisterColorHandlersEvent.Block(e.getBlockColors()));
        });
        on(bus, net.minecraftforge.client.event.RegisterColorHandlersEvent.Item.class, e -> {
            Colors.apply(e.getItemColors());
            ModLoader.post(new RegisterColorHandlersEvent.Item(e.getItemColors(), e.getBlockColors()));
        });
        on(bus, net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions.class, e -> ModLoader.post(new EntityRenderersEvent.RegisterLayerDefinitions(e::registerLayerDefinition)));
        on(bus, net.minecraftforge.client.event.EntityRenderersEvent.AddLayers.class, e -> {
            Map<PlayerSkin$Model, EntityRenderer<? extends Player>> skins = new EnumMap<>(PlayerSkin$Model.class);
            for (PlayerSkin$Model model : PlayerSkin$Model.values()) if (e.getSkins().contains(model.id())) skins.put(model, e.getSkin(model.id()));
            ModLoader.post(new EntityRenderersEvent.AddLayers(Minecraft.getInstance().getEntityRenderDispatcher().renderers, skins, context(e)));
        });
        on(bus, net.minecraftforge.client.event.ModelEvent.RegisterGeometryLoaders.class, e -> ModLoader.post(new ModelEvent.RegisterGeometryLoaders(((GeometryLoadersAccessor) e).nexus$loaders())));
        on(bus, net.minecraftforge.client.event.ModelEvent.RegisterAdditional.class, e -> {
            ADDITIONAL.clear();
            ModLoader.post(new ModelEvent.RegisterAdditional((Set) ADDITIONAL));
            // For a name with a variant the game looks for the states of a block.
            ADDITIONAL.forEach(id -> e.register(plain(id)));
        });
        on(bus, net.minecraftforge.client.event.ModelEvent.ModifyBakingResult.class, e -> {
            // Other mods also have models here whose names say no variant, and which are not of the kind that listeners expect.
            Map<ResourceLocation, BakedModel> named = new HashMap<>();
            e.getModels().forEach((id, model) -> { if (id instanceof ModelResourceLocation) named.put(id, model); });
            for (ModelResourceLocation id : ADDITIONAL) if (e.getModels().containsKey(plain(id))) named.put(id, e.getModels().get(plain(id)));
            ModLoader.post(new ModelEvent.ModifyBakingResult((Map) named));
            e.getModels().putAll(named);
        });
        on(bus, net.minecraftforge.client.event.ModelEvent.BakingCompleted.class, e -> ModLoader.post(new ModelEvent.BakingCompleted(e.getModelManager(), (Map) e.getModels(), e.getModelBakery())));
        game();
    }

    private static void game() {
        on(TickEvent.ClientTickEvent.class, e -> NeoForge.EVENT_BUS.post(e.phase == TickEvent.Phase.START ? new ClientTickEvent.Pre() : new ClientTickEvent.Post()));
        on(net.minecraftforge.event.entity.player.ItemTooltipEvent.class, e -> NeoForge.EVENT_BUS.post(new ItemTooltipEvent(e.getItemStack(), e.getEntity(), e.getToolTip(), e.getFlags(), Item$TooltipContext.of(Minecraft.getInstance().level))));
        on(net.minecraftforge.client.event.ScreenEvent.Init.Post.class, e -> NeoForge.EVENT_BUS.post(new ScreenEvent.Init.Post(e.getScreen(), new ArrayList<>(e.getListenersList()), e::addListener, e::removeListener)));
        on(net.minecraftforge.client.event.InputEvent.Key.class, e -> NeoForge.EVENT_BUS.post(new InputEvent.Key()));
        on(net.minecraftforge.client.event.InputEvent.MouseButton.Pre.class, e -> NeoForge.EVENT_BUS.post(new InputEvent.MouseButton.Pre()));
        on(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingIn.class, e -> NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingIn(e.getMultiPlayerGameMode(), e.getPlayer(), e.getConnection())));
        on(net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut.class, e -> {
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
        ModLoader.post(new RegisterMenuScreensEvent(MenuScreens.SCREENS));
        ModLoader.post(new EntityRenderersEvent.RegisterRenderers());
        ModLoader.post(new FMLClientSetupEvent());
    }

    /** The Forge for Minecraft 1.20 does not tell the context. Nothing in the bundled mods asks for it. */
    private static net.minecraft.client.renderer.entity.EntityRendererProvider.Context context(net.minecraftforge.client.event.EntityRenderersEvent.AddLayers event) {
        try {
            return event.getContext();
        } catch (NoSuchMethodError e) {
            return null;
        }
    }
}
