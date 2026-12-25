// Modified for Industrial Nexus (2026-12): ported to Minecraft 26.3.
package industrialnexus.extremereactors;

import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import industrialnexus.extremereactors.computer.ComputerCraft;
import industrialnexus.extremereactors.machine.MachineManager;
import industrialnexus.extremereactors.mekanism.Mekanism;
import industrialnexus.extremereactors.net.Payloads;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

/**
 * An unofficial rewrite of Extreme Reactors 2 that needs no other mod. Game values, textures and translations come from the
 * original (MIT); the code was written for Industrial Nexus and contains nothing of ZeroCore 2.
 */
@Mod(ExtremeReactors.ID)
public final class ExtremeReactors {
    public static final String ID = "bigreactors";

    public ExtremeReactors(IEventBus bus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SYNCED, Config.SPEC);
        Content.register(bus);
        bus.addListener(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent.class, ExtremeReactors::capabilities);
        bus.addListener(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent.class, Payloads::register);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.BlockEvent.NeighborNotifyEvent.class, MachineManager::onNotify);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.LevelTickEvent.Post.class, MachineManager::onTick);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.LevelEvent.Unload.class, MachineManager::onUnload);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStoppedEvent.class, MachineManager::onStopped);
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent event) -> GameData.tagsChanged());
        NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> event.sendRecipes(Content.REPROCESSOR_RECIPE.get(),
                Content.FLUIDIZER_SOLID_RECIPE.get(), Content.FLUIDIZER_SOLID_MIX_RECIPE.get(), Content.FLUIDIZER_FLUID_MIX_RECIPE.get()));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ID, path);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        if (ModList.get().isLoaded("computercraft")) {
            ComputerCraft.capabilities(event);
        }
        Mekanism.capabilities(event);
        for (var type : Content.entityTypes()) {
            // Ports only work in a complete machine, and only on their outer side.
            event.registerBlockEntity(Capabilities.Energy.BLOCK, type, (part, side) ->
                    part.machine() != null && (side == null || side == part.facing()) ? part.energyHandler() : null);
            event.registerBlockEntity(Capabilities.Fluid.BLOCK, type, (part, side) ->
                    part.machine() != null && (side == null || side == part.facing()) ? part.fluidHandler() : null);
            event.registerBlockEntity(Capabilities.Item.BLOCK, type, (part, side) ->
                    part.machine() != null && (side == null || side == part.facing()) ? part.itemHandler() : null);
        }
    }
}
