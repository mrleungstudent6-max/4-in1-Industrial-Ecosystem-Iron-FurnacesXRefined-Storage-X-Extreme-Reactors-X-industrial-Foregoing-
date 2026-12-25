package industrialnexus.extremereactors.client;

import industrialnexus.extremereactors.block.InnerBlock;
import industrialnexus.extremereactors.block.GlassBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.PartType;
import net.minecraft.resources.ResourceLocation;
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
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ExtremeReactors.ID, dist = Dist.CLIENT)
public final class ClientSetup {
    /** The machine recipes of the server, for recipe viewers. */
    private static RecipeMap recipes = RecipeMap.EMPTY;

    public ClientSetup(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener((RegisterMenuScreensEvent event) -> event.register(Content.MENU.get(), PartScreen::new));
        bus.addListener(RegisterClientExtensionsEvent.class, ClientSetup::fluids);
        bus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(ClientSetup::renderLayers));
        bus.addListener(net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers.class, ClientSetup::renderers);
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent.class, Tooltips::add);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (RecipesReceivedEvent event) -> recipes = event.getRecipeMap());
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> recipes = RecipeMap.EMPTY);
    }

    public static RecipeMap recipes() {
        return recipes;
    }

    private static void fluids(RegisterClientExtensionsEvent event) {
        for (Content.FluidSet fluid : Content.FLUID_SETS) {
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return ResourceLocation.withDefaultNamespace("block/water_still");
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return ResourceLocation.withDefaultNamespace("block/water_flow");
                }

                @Override
                public int getTintColor() {
                    return 0xff000000 | fluid.color();
                }
            }, fluid.source().get().getFluidType());
        }
    }

    // Minecraft 1.21.11 does not work out by itself which textures can be seen through.
    private static void renderLayers() {
        for (Content.FluidSet fluid : Content.FLUID_SETS) {
            ItemBlockRenderTypes.setRenderLayer(fluid.source().get(), ChunkSectionLayer.TRANSLUCENT);
            ItemBlockRenderTypes.setRenderLayer(fluid.flowing().get(), ChunkSectionLayer.TRANSLUCENT);
        }
        for (Block block : BuiltInRegistries.BLOCK) {
            if (block instanceof GlassBlock) {
                ItemBlockRenderTypes.setRenderLayer(block, ChunkSectionLayer.TRANSLUCENT);
            } else if (block instanceof InnerBlock) {
                ItemBlockRenderTypes.setRenderLayer(block, ChunkSectionLayer.CUTOUT);
            }
        }
    }

    private static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Content.entityType(PartType.CONTROL_ROD), FuelRenderer::new);
        event.registerBlockEntityRenderer(Content.entityType(PartType.BEARING), InsideRenderer::new);
        event.registerBlockEntityRenderer(Content.entityType(PartType.CONTROLLER), FluidRenderer::new);
        event.registerBlockEntityRenderer(Content.entityType(PartType.STATUS), StatusRenderer::new);
    }
}
