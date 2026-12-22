package industrialnexus.neo.forge.client;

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
import industrialnexus.neo.neoforge.client.event.RegisterFluidModelsEvent;
import industrialnexus.neo.neoforge.client.event.RegisterKeyMappingsEvent;
import industrialnexus.neo.neoforge.client.event.RegisterParticleGroupsEvent;
import industrialnexus.neo.neoforge.client.event.ScreenEvent;
import industrialnexus.neo.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import industrialnexus.neo.neoforge.client.registries.NeoForgeClientRegistries;
import industrialnexus.neo.neoforge.common.NeoForge;
import industrialnexus.neo.neoforge.event.entity.player.ItemTooltipEvent;
import industrialnexus.neo.neoforge.server.ServerLifecycleHooks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.network.PacketProcessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.event.TickEvent;
import org.jspecify.annotations.Nullable;

public final class ForgeClient {
    private ForgeClient() {}

    public static @Nullable Player player() { return Minecraft.getInstance().player; }

    public static PacketProcessor messages() { return Minecraft.getInstance().packetProcessor(); }

    /** Listens to what Forge asks while the game starts, and to what happens later. */
    public static void init() {
        net.minecraftforge.client.event.RegisterKeyMappingsEvent.BUS.addListener(e -> { ModLoader.post(new RegisterKeyMappingsEvent(e::register)); });
        net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent.BUS.addListener(e -> { ModLoader.post(new RegisterClientTooltipComponentFactoriesEvent(e)); });
        net.minecraftforge.client.event.RegisterColorHandlersEvent.Block.BUS.addListener(e -> { ModLoader.post(new RegisterColorHandlersEvent.BlockTintSources(e::register)); });
        net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions.BUS.addListener(e -> { ModLoader.post(new EntityRenderersEvent.RegisterLayerDefinitions(e::registerLayerDefinition)); });
        ModelEvent.BakeFluidModels.BUS.addListener(e -> {
            BiConsumer<Fluid, FluidModel.Unbaked> output = (fluid, model) -> e.register(fluid, model.bake(e.materials(), () -> "fluid model of " + fluid));
            ClientHooks.registerFluidModels(output);
            ModLoader.post(new RegisterFluidModelsEvent(output));
        });
        TickEvent.ClientTickEvent.Pre.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new ClientTickEvent.Pre()); });
        TickEvent.ClientTickEvent.Post.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new ClientTickEvent.Post()); });
        net.minecraftforge.event.entity.player.ItemTooltipEvent.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new ItemTooltipEvent(e.getItemStack(), e.getEntity(), e.getToolTip(), e.getFlags(), e.getContext(), e.getDisplay())); });
        net.minecraftforge.client.event.ScreenEvent.Init.Post.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new ScreenEvent.Init.Post(e.getScreen(), new ArrayList<>(e.getListenersList()), e::addListener, e::removeListener)); });
        net.minecraftforge.client.event.InputEvent.Key.BUS.addListener(e -> { NeoForge.EVENT_BUS.post(new InputEvent.Key()); });
        net.minecraftforge.client.event.InputEvent.MouseButton.Pre.BUS.addListener(e -> {
            NeoForge.EVENT_BUS.post(new InputEvent.MouseButton.Pre());
            return false;
        });
        net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(e -> {
            NeoForge.EVENT_BUS.post(new ClientPlayerNetworkEvent.LoggingOut(e.getMultiPlayerGameMode(), e.getPlayer(), e.getConnection()));
            if (ServerLifecycleHooks.getCurrentServer() == null) ModConfig.unloadAll(ModConfig.Type.SYNCED);
        });
    }

    public static void register() {
        ClientHooks.registerContent();
        BuiltInClientRegistries.REGISTRY.forEach(ModLoader::register);
        ModLoader.register(NeoForgeClientRegistries.BLOCK_STATE_MODEL_TYPE);
        ModLoader.post(new RegisterClientExtensionsEvent());
    }

    public static void setup() {
        Map<ParticleRenderType, Function<ParticleEngine, ParticleGroup<?>>> particles = new HashMap<>();
        ModLoader.post(new RegisterParticleGroupsEvent(particles, new ArrayList<>()));
        particles.forEach(ParticleEngine::registerParticleGroup);
        ModLoader.post(new FMLClientSetupEvent());
    }

    public static void receive(SyncPayloads.Recipes payload) {
        Set<RecipeType<?>> types = payload.recipes().stream().<RecipeType<?>>map(holder -> holder.value().getType()).collect(Collectors.toSet());
        NeoForge.EVENT_BUS.post(new RecipesReceivedEvent(types, ClientHooks.recipes(payload.recipes())));
    }
}
