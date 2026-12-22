package industrialnexus.extremereactors.client;







import industrialnexus.extremereactors.net.PartMenu;
import industrialnexus.extremereactors.entity.PartEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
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
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.world.item.crafting.RecipeMap;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ExtremeReactors.ID, dist = Dist.CLIENT)
public final class ClientSetup {
    /** The machine recipes of the server, for recipe viewers. */
    private static RecipeMap recipes = RecipeMap.EMPTY;

    public ClientSetup(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        var screens = DependentDeferredRegister.createMenuScreens(ExtremeReactors.ID);
        screens.registerScreen((DeferredHolder<MenuType<?>, MenuType<PartMenu>>) (Object) Content.MENU, PartScreen::new);
        screens.register(bus);
        var renderers = DependentDeferredRegister.createBlockEntityRenderers(ExtremeReactors.ID);
        renderers.registerRenderer(type(PartType.CONTROL_ROD), FuelRenderer::new);
        renderers.registerRenderer(type(PartType.BEARING), InsideRenderer::new);
        renderers.registerRenderer(type(PartType.CONTROLLER), FluidRenderer::new);
        renderers.registerRenderer(type(PartType.STATUS), StatusRenderer::new);
        renderers.register(bus);
        bus.addListener(RegisterFluidModelsEvent.class, ClientSetup::fluids);
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, Tooltips::add);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, RecipesReceivedEvent.class, event -> recipes = event.getRecipeMap());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> recipes = RecipeMap.EMPTY);
    }

    public static RecipeMap recipes() {
        return recipes;
    }

    private static void fluids(RegisterFluidModelsEvent event) {
        for (Content.FluidSet fluid : Content.FLUID_SETS) {
            event.register(fluid.source(), new FluidModel.Unbaked(new Material(Identifier.withDefaultNamespace("block/water_still"), true),
                    new Material(Identifier.withDefaultNamespace("block/water_flow"), true), null,
                    FluidTintSources.constant(0xff000000 | fluid.color())));
        }
    }

    @SuppressWarnings("unchecked")
    private static <E extends PartEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<E>> type(PartType type) {
        return (DeferredHolder<BlockEntityType<?>, BlockEntityType<E>>) (Object) Content.entityHolder(type);
    }
}
