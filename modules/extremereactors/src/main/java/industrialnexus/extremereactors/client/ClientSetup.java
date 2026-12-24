package industrialnexus.extremereactors.client;

import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.PartType;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ExtremeReactors.ID, dist = Dist.CLIENT)
public final class ClientSetup {
    /** The machine recipes of the server, for recipe viewers. */
    private static RecipeMap recipes = RecipeMap.EMPTY;

    public ClientSetup(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener((RegisterMenuScreensEvent event) -> event.register(Content.MENU.get(), PartScreen::new));
        bus.addListener(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent.class, ClientSetup::fluids);
        bus.addListener(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers.class, ClientSetup::renderers);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent.class, Tooltips::add);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (RecipesReceivedEvent event) -> recipes = event.getRecipeMap());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> recipes = RecipeMap.EMPTY);
    }

    public static RecipeMap recipes() {
        return recipes;
    }

    private static void fluids(RegisterFluidModelsEvent event) {
        for (Content.FluidSet fluid : Content.FLUID_SETS) {
            event.register(new FluidModel.Unbaked(new Material(Identifier.withDefaultNamespace("block/water_still"), true),
                    new Material(Identifier.withDefaultNamespace("block/water_flow"), true), null,
                    FluidTintSources.constant(0xff000000 | fluid.color())), fluid.source(), fluid.flowing());
        }
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Content.entityType(PartType.CONTROL_ROD), FuelRenderer::new);
        event.registerBlockEntityRenderer(Content.entityType(PartType.BEARING), InsideRenderer::new);
        event.registerBlockEntityRenderer(Content.entityType(PartType.CONTROLLER), FluidRenderer::new);
        event.registerBlockEntityRenderer(Content.entityType(PartType.STATUS), StatusRenderer::new);
    }
}
