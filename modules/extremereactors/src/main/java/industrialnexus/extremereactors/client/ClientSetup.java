package industrialnexus.extremereactors.client;







import industrialnexus.extremereactors.block.InnerBlock;
import industrialnexus.extremereactors.block.GlassBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.PartType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = ExtremeReactors.ID, dist = Dist.CLIENT)
public final class ClientSetup {
    public ClientSetup(IEventBus bus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        bus.addListener(RegisterMenuScreensEvent.class, event -> event.register(Content.MENU.get(), PartScreen::new));
        bus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            event.registerBlockEntityRenderer(Content.entityType(PartType.CONTROL_ROD), FuelRenderer::new);
            event.registerBlockEntityRenderer(Content.entityType(PartType.BEARING), InsideRenderer::new);
            event.registerBlockEntityRenderer(Content.entityType(PartType.CONTROLLER), FluidRenderer::new);
            event.registerBlockEntityRenderer(Content.entityType(PartType.STATUS), StatusRenderer::new);
        });
        bus.addListener(RegisterClientExtensionsEvent.class, ClientSetup::fluids);
        bus.addListener(RegisterColorHandlersEvent.Item.class, event -> {
            for (Content.FluidSet fluid : Content.FLUID_SETS) {
                event.register((stack, layer) -> layer == 1 ? 0xff000000 | fluid.color() : -1, fluid.bucket().get());
            }
        });
        bus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(() -> {
            for (Content.FluidSet fluid : Content.FLUID_SETS) {
                ItemBlockRenderTypes.setRenderLayer(fluid.source().get(), RenderType.translucent());
                ItemBlockRenderTypes.setRenderLayer(fluid.flowing().get(), RenderType.translucent());
            }
            for (Block block : BuiltInRegistries.BLOCK) {
                if (block instanceof GlassBlock) {
                    ItemBlockRenderTypes.setRenderLayer(block, RenderType.translucent());
                } else if (block instanceof InnerBlock) {
                    ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutout());
                }
            }
        }));
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, Tooltips::add);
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
            }, fluid.type().get());
        }
    }
}
