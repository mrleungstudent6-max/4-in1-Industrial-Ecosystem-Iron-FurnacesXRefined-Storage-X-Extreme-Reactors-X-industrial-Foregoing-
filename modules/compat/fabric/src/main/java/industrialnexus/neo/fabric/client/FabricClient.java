package industrialnexus.neo.fabric.client;

import industrialnexus.neo.fabric.RecipesPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.registries.BuiltInRegistries;
import industrialnexus.neo.ext.IFluidExt;
import industrialnexus.neo.ext.Overrides;
import industrialnexus.neo.ext.client.ClientHooks;
import industrialnexus.neo.fabric.ConfigPayload;
import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.fml.config.ModConfig;
import industrialnexus.neo.fml.event.lifecycle.FMLClientSetupEvent;
import industrialnexus.neo.neoforge.client.event.ClientPlayerNetworkEvent;
import industrialnexus.neo.neoforge.client.event.ClientTickEvent;
import industrialnexus.neo.neoforge.client.event.EntityRenderersEvent;
import industrialnexus.neo.neoforge.client.event.ModelEvent;
import industrialnexus.neo.neoforge.client.event.RecipesReceivedEvent;
import industrialnexus.neo.neoforge.client.event.RegisterColorHandlersEvent;
import industrialnexus.neo.neoforge.client.event.RegisterKeyMappingsEvent;
import industrialnexus.neo.neoforge.client.event.ScreenEvent;
import industrialnexus.neo.neoforge.client.model.standalone.StandaloneModelKey;
import industrialnexus.neo.neoforge.client.model.standalone.UnbakedStandaloneModel;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.entity.player.ItemTooltipEvent;
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.UnbakedExtraModel;
import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.world.item.crafting.RecipeType;

public final class FabricClient implements ClientModInitializer {
    private static final java.util.List<net.minecraft.world.item.crafting.RecipeHolder<?>> RECIPES = new ArrayList<>();

    @Override
    public void onInitializeClient() {
        ClientHooks.registerContent();
        ClientHooks.registerScreens();
        ModLoader.post(new EntityRenderersEvent.RegisterRenderers());
        ModLoader.post(new RegisterKeyMappingsEvent(KeyBindingHelper::registerKeyBinding));
        ClientHooks.registerFluids();
        // Other fluids get a type by their tags, which are not there yet, and have their look from elsewhere.
        Overrides typed = new Overrides(IFluidExt.class, "getFluidType");
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (!typed.in(fluid)) continue;
            var look = ClientHooks.FLUID_TYPES.get(fluid.getFluidType());
            if (look != null) FluidRenderHandlerRegistry.INSTANCE.register(fluid, new FluidLook(look));
        }
        ModLoader.post(new RegisterColorHandlersEvent.Block(ColorProviderRegistry.BLOCK::register));
        ModLoader.post(new EntityRenderersEvent.RegisterLayerDefinitions((layer, definition) -> EntityModelLayerRegistry.registerModelLayer(layer, definition::get)));
        ModelLoadingPlugin.register(context -> {
            Map<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> models = new HashMap<>();
            ModLoader.post(new ModelEvent.RegisterStandalone(models));
            models.forEach((key, model) -> add(context, key, model));
        });
        events();
        ModLoader.post(new FMLClientSetupEvent());
    }

    @SuppressWarnings("unchecked")
    private static <T> void add(ModelLoadingPlugin.Context context, StandaloneModelKey<T> key, UnbakedStandaloneModel<?> model) {
        UnbakedStandaloneModel<T> unbaked = (UnbakedStandaloneModel<T>) model;
        context.addModel(FabricClientPlatform.key(key), new UnbakedExtraModel<T>() {
            @Override
            public T bake(ModelBaker baker) { return unbaked.bake(baker); }

            @Override
            public void resolveDependencies(ResolvableModel.Resolver resolver) { unbaked.resolveDependencies(resolver); }
        });
    }

    @SuppressWarnings("unchecked")
    private static void events() {
        ClientTickEvents.START_CLIENT_TICK.register(client -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Pre()));
        ClientTickEvents.END_CLIENT_TICK.register(client -> NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()));
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> NeoForge.EVENT_BUS.post(new ItemTooltipEvent(stack, Minecraft.getInstance().player, lines, flag, context)));
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            List<AbstractWidget> widgets = Screens.getButtons(screen);
            NeoForge.EVENT_BUS.post(new ScreenEvent.Init.Post(screen, new ArrayList<>(widgets), added -> { if (added instanceof AbstractWidget widget) widgets.add(widget); }, removed -> { if (removed instanceof AbstractWidget widget) widgets.remove(widget); }));
        });
        ClientPlayNetworking.registerGlobalReceiver(RecipesPayload.TYPE, (payload, context) -> {
            RECIPES.addAll(payload.recipes());
            if (!payload.last()) return;
            var recipes = java.util.List.copyOf(RECIPES);
            RECIPES.clear();
            Set<RecipeType<?>> types = recipes.stream().<RecipeType<?>>map(holder -> holder.value().getType()).collect(Collectors.toSet());
            NeoForge.EVENT_BUS.post(new RecipesReceivedEvent(types, ClientHooks.recipes(recipes)));
            if (net.fabricmc.loader.api.FabricLoader.getInstance().getObjectShare().get("refinedstorage:client_recipes") instanceof java.util.function.Consumer<?> receiver)
                ((java.util.function.Consumer<java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<?>>>) receiver).accept(recipes);
        });
        ClientConfigurationNetworking.registerGlobalReceiver(ConfigPayload.TYPE, (payload, context) -> { if (ServerLifecycleHooks.getCurrentServer() == null) payload.files().forEach(ModConfig::acceptRemote); });
        ClientPlayConnectionEvents.DISCONNECT.register((listener, client) -> client.execute(() -> {
            RECIPES.clear();
            NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut(client.gameMode, client.player, listener.getConnection()));
            if (ServerLifecycleHooks.getCurrentServer() == null) ModConfig.unloadAll(ModConfig.Type.SERVER);
        }));
    }
}
