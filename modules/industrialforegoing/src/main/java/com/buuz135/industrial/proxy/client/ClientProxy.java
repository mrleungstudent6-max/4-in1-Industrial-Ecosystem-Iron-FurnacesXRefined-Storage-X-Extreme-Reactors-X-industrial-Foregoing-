/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package com.buuz135.industrial.proxy.client;









import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.core.registries.ClientRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.bus.api.IEventBus;
import com.buuz135.industrial.IndustrialForegoing;
import com.buuz135.industrial.api.conveyor.ConveyorUpgradeFactory;
import com.buuz135.industrial.api.transporter.TransporterTypeFactory;
import com.buuz135.industrial.block.generator.tile.MycelialReactorTile;
import com.buuz135.industrial.block.tile.IndustrialAreaWorkingTile;
import com.buuz135.industrial.block.transportstorage.ConveyorBlock;
import com.buuz135.industrial.block.transportstorage.tile.ConveyorTile;
import com.buuz135.industrial.block.transportstorage.tile.TransporterTile;
import com.buuz135.industrial.entity.InfinityLauncherProjectileEntity;
import com.buuz135.industrial.entity.InfinityNukeEntity;
import com.buuz135.industrial.entity.InfinityTridentEntity;
import com.buuz135.industrial.entity.client.*;
import com.buuz135.industrial.fluid.OreTitaniumFluidType;
import com.buuz135.industrial.gui.conveyor.ContainerConveyor;
import com.buuz135.industrial.gui.conveyor.GuiConveyor;
import com.buuz135.industrial.gui.transporter.ContainerTransporter;
import com.buuz135.industrial.gui.transporter.GuiTransporter;
import com.buuz135.industrial.item.MobImprisonmentToolItem;
import com.buuz135.industrial.item.infinity.InfinityTier;
import com.buuz135.industrial.item.infinity.ItemInfinity;
import com.buuz135.industrial.module.*;
import com.buuz135.industrial.plugin.RecipeViewerHelper;
import com.buuz135.industrial.proxy.CommonProxy;
import com.buuz135.industrial.proxy.client.event.IFClientEvents;
import com.buuz135.industrial.proxy.client.model.ConveyorBlockModel;
import com.buuz135.industrial.proxy.client.model.TransporterBlockModel;
import com.buuz135.industrial.proxy.client.particle.ParticleVex;
import com.buuz135.industrial.proxy.client.render.*;
import com.buuz135.industrial.proxy.client.render.item.HydroponicSimProcessorISTER;
import com.buuz135.industrial.proxy.network.BackpackOpenMessage;
import com.buuz135.industrial.utils.ItemStackUtils;
import com.buuz135.industrial.utils.Reference;
import com.hrznstudio.titanium.event.handler.EventManager;
import com.hrznstudio.titanium.fluid.ClientFluidTypeExtensions;
import com.hrznstudio.titanium.module.BlockWithTile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.client.model.standalone.SimpleUnbakedStandaloneModel;
import net.neoforged.neoforge.client.model.standalone.StandaloneModelKey;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.*;

@EventBusSubscriber(Dist.CLIENT)
public class ClientProxy extends CommonProxy {

    public static final Identifier CAT_EARS_MODEL_ID = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "block/catears");
    public static final StandaloneModelKey<BlockStateModel> CAT_EARS_MODEL = new StandaloneModelKey<>(CAT_EARS_MODEL_ID::toString);
    public static final Map<Identifier, StandaloneModelKey<BlockStateModelPart>> CONVEYOR_UPGRADES_CACHE = new HashMap<>();
    public static final Map<Identifier, StandaloneModelKey<BlockStateModelPart>> TRANSPORTER_CACHE = new HashMap<>();
    public static final ContextKey<UUID> PLAYER_ID = new ContextKey<>(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "player_id"));
    public static Identifier GUI = Identifier.fromNamespaceAndPath(Reference.MOD_ID, "textures/gui/machines.png");

    public static KeyMapping OPEN_BACKPACK;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> new ClientProxy().run());
    }

    /** The registries of the client; called from the constructor of the mod. */
    public static void registerClientRegistries(IEventBus bus) {
        var screens = DependentDeferredRegister.createMenuScreens(Reference.MOD_ID);
        screens.registerScreen((DeferredHolder<MenuType<?>, MenuType<ContainerTransporter>>) (Object) ContainerTransporter.TYPE, GuiTransporter::new);
        screens.registerScreen((DeferredHolder<MenuType<?>, MenuType<ContainerConveyor>>) (Object) ContainerConveyor.TYPE, GuiConveyor::new);
        screens.register(bus);
        registerRenderers(bus);
        var itemModels = DeferredRegister.create(ClientRegistries.ITEM_MODEL_TYPE, Reference.MOD_ID);
        itemModels.register("hydroponic_processor", () -> HydroponicSimProcessorISTER.Unbaked.CODEC);
        itemModels.register(bus);
        var tints = DeferredRegister.create(ClientRegistries.ITEM_TINT_SOURCE_TYPE, Reference.MOD_ID);
        tints.register("infinity_tier", () -> InfinityTierTint.CODEC);
        tints.register("imprisoned_mob", () -> ImprisonedMobTint.CODEC);
        tints.register(bus);
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        OPEN_BACKPACK = new KeyMapping("key.industrialforegoing.backpack.desc", InputConstants.UNKNOWN.getValue(),
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "category")));
        event.register(OPEN_BACKPACK);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (OPEN_BACKPACK != null && OPEN_BACKPACK.consumeClick()) {
            IndustrialForegoing.NETWORK.sendToServer(new BackpackOpenMessage(Minecraft.getInstance().hasControlDown()));
        }
    }

    @SubscribeEvent
    public static void registerStandaloneModels(ModelEvent.RegisterStandalone event) {
        event.register(CAT_EARS_MODEL, SimpleUnbakedStandaloneModel.blockStateModel(CAT_EARS_MODEL_ID));
        CONVEYOR_UPGRADES_CACHE.clear();
        TRANSPORTER_CACHE.clear();
        for (var factory : TransporterTypeFactory.FACTORIES) {
            for (var side : factory.getValidFacings()) {
                for (var action : TransporterTypeFactory.TransporterAction.values()) {
                    registerTransportModel(event, TRANSPORTER_CACHE, factory.getModel(side, action));
                }
            }
        }
        for (var factory : ConveyorUpgradeFactory.FACTORIES) {
            for (var side : factory.getValidFacings()) {
                for (var facing : ConveyorBlock.FACING.getPossibleValues()) {
                    registerTransportModel(event, CONVEYOR_UPGRADES_CACHE, factory.getModel(side, facing));
                }
            }
        }
    }

    private static void registerTransportModel(ModelEvent.RegisterStandalone event,
                                               Map<Identifier, StandaloneModelKey<BlockStateModelPart>> models, Identifier id) {
        var key = new StandaloneModelKey<BlockStateModelPart>(id::toString);
        if (models.putIfAbsent(id, key) == null) {
            event.register(key, SimpleUnbakedStandaloneModel.simpleModelWrapper(id));
        }
    }

    @SubscribeEvent
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        event.getBakingResult().blockStateModels().replaceAll((state, model) -> {
            if (state.is(ModuleTransportStorage.CONVEYOR.getBlock())) return new ConveyorBlockModel(model);
            if (state.is(ModuleTransportStorage.TRANSPORTER.getBlock())) return new TransporterBlockModel(model);
            return model;
        });
    }

    @SubscribeEvent
    public static void registerRenderStates(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState state) {
                state.setRenderData(PLAYER_ID, avatar.getUUID());
            }
        });
    }

    private static void registerRenderers(IEventBus bus) {
        var event = DependentDeferredRegister.createBlockEntityRenderers(Reference.MOD_ID);
        var entities = DependentDeferredRegister.createEntityRenderers(Reference.MOD_ID);
        registerAreaRender(event, ModuleCore.FLUID_EXTRACTOR);
        registerAreaRender(event, ModuleAgricultureHusbandry.PLANT_GATHERER);
        registerAreaRender(event, ModuleAgricultureHusbandry.PLANT_SOWER);
        registerAreaRender(event, ModuleAgricultureHusbandry.SEWER);
        registerAreaRender(event, ModuleAgricultureHusbandry.PLANT_FERTILIZER);
        registerAreaRender(event, ModuleAgricultureHusbandry.SLAUGHTER_FACTORY);
        registerAreaRender(event, ModuleAgricultureHusbandry.ANIMAL_RANCHER);
        registerAreaRender(event, ModuleAgricultureHusbandry.ANIMAL_FEEDER);
        registerAreaRender(event, ModuleAgricultureHusbandry.ANIMAL_BABY_SEPARATOR);
        registerAreaRender(event, ModuleAgricultureHusbandry.MOB_CRUSHER);
        registerAreaRender(event, ModuleAgricultureHusbandry.WITHER_BUILDER);
        registerAreaRender(event, ModuleMisc.STASIS_CHAMBER);
        registerAreaRender(event, ModuleResourceProduction.BLOCK_BREAKER);
        registerAreaRender(event, ModuleResourceProduction.BLOCK_PLACER);
        registerAreaRender(event, ModuleResourceProduction.FLUID_COLLECTOR);
        registerAreaRender(event, ModuleResourceProduction.FLUID_PLACER);
        registerAreaRender(event, ModuleResourceProduction.LASER_DRILL);
        registerAreaRender(event, ModuleResourceProduction.MARINE_FISHER);
        registerAreaRender(event, ModuleAgricultureHusbandry.MOB_DUPLICATOR);
        registerAreaRender(event, ModuleMisc.MOB_DETECTOR);

        event.registerRenderer((DeferredHolder<BlockEntityType<?>, BlockEntityType<MycelialReactorTile>>) (Object) ModuleGenerator.MYCELIAL_REACTOR.type(), MycelialReactorTESR::new);

        entities.registerRenderer((DeferredHolder<EntityType<?>, EntityType<InfinityTridentEntity>>) (Object) ModuleTool.TRIDENT_ENTITY_TYPE, InfinityTridentRenderer::new);
        entities.registerRenderer((DeferredHolder<EntityType<?>, EntityType<InfinityNukeEntity>>) (Object) ModuleTool.INFINITY_NUKE_ENTITY_TYPE, InfinityNukeRenderer::new);
        entities.registerRenderer((DeferredHolder<EntityType<?>, EntityType<InfinityLauncherProjectileEntity>>) (Object) ModuleTool.INFINITY_LAUNCHER_PROJECTILE_ENTITY_TYPE, InfinityLauncherProjectileRenderer::new);

        event.registerRenderer((DeferredHolder<BlockEntityType<?>, BlockEntityType<TransporterTile>>) (Object) ModuleTransportStorage.TRANSPORTER.type(), TransporterTESR::new);

        event.registerRenderer((DeferredHolder<BlockEntityType<?>, BlockEntityType<ConveyorTile>>) (Object) ModuleTransportStorage.CONVEYOR.type(), FluidConveyorTESR::new);
        event.register(bus);
        entities.register(bus);
    }

    private static void registerAreaRender(DependentDeferredRegister.BlockEntityRenderers event, BlockWithTile pair) {
        event.registerRenderer((DeferredHolder<BlockEntityType<?>, BlockEntityType<IndustrialAreaWorkingTile>>) (Object) pair.type(),
                // A new object every time: a registry does not accept the same value twice.
                new BlockEntityRendererProvider<IndustrialAreaWorkingTile, WorkingAreaTESR.State>() {
                    @Override
                    public BlockEntityRenderer<IndustrialAreaWorkingTile, WorkingAreaTESR.State> create(Context context) {
                        return new WorkingAreaTESR(context);
                    }
                });
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (PlayerModelType skin : event.getSkins()) {
            var playerRenderer = event.getPlayerRenderer(skin);
            if (playerRenderer != null) {
                playerRenderer.addLayer(new ContributorsCatEarsRender(playerRenderer));
                playerRenderer.addLayer(new InfinityLauncherProjectileArmorLayer(playerRenderer,
                        new InfinityLauncherProjectileModel(Minecraft.getInstance().getEntityModels().bakeLayer(InfinityLauncherProjectileRenderer.PROJECTILE_LAYER))));
            }
        }
    }

    public static IClientFluidExtensions createFluidRenderProperties(String name) {
        String texture = "block/fluids/" + name;
        return new ClientFluidTypeExtensions(
                Identifier.fromNamespaceAndPath(Reference.MOD_ID, texture + "_still"),
                Identifier.fromNamespaceAndPath(Reference.MOD_ID, texture + "_flow"));
    }

    @SubscribeEvent
    public static void registerFluidModels(RegisterFluidModelsEvent event) {
        for (var fluid : List.of(ModuleCore.RAW_ORE_MEAT, ModuleCore.FERMENTED_ORE_MEAT)) {
            event.register(fluid.getSourceFluid(), new FluidModel.Unbaked(new Material(fluid.getStillTexture()), new Material(fluid.getFlowingTexture()),
                    null, new OreTitaniumFluidType.Client()));
        }
    }

    @SubscribeEvent
    public static void registerParticleGroups(RegisterParticleGroupsEvent event) {
        event.register(ParticleVex.RENDER, ParticleVex.Group::new);
    }

    @SubscribeEvent
    public static void layerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(InfinityTridentRenderer.TRIDENT_LAYER, InfinityTridentModel::createBodyLayer);
        event.registerLayerDefinition(InfinityNukeRenderer.NUKE_LAYER, InfinityNukeModel::createBodyLayer);
        event.registerLayerDefinition(InfinityNukeRenderer.NUKE_ARMED_LAYER, () -> InfinityNukeModelArmed.createBodyLayer(new CubeDeformation(0f)));
        event.registerLayerDefinition(InfinityNukeRenderer.NUKE_ARMED_BIG_LAYER, () -> InfinityNukeModelArmed.createBodyLayer(new CubeDeformation(0.2f)));
        event.registerLayerDefinition(InfinityLauncherProjectileRenderer.PROJECTILE_LAYER, InfinityLauncherProjectileModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerBlockTints(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(java.util.List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return -1;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
                return level.getBlockEntity(pos) instanceof ConveyorTile conveyor ? ARGB.opaque(conveyor.getColor()) : -1;
            }
        }), ModuleTransportStorage.CONVEYOR.getBlock());
    }

    @Override
    public void run() {

        NeoForge.EVENT_BUS.register(new IFClientEvents());
        RecipeViewerHelper.registerRecipeSync();

        //((IReloadableResourceManager) Minecraft.getInstance().getResourceManager()).addReloadListener(resourceManager -> FluidUtils.colorCache.clear());

        EventManager.forge(ItemTooltipEvent.class).filter(event -> BuiltInRegistries.ITEM.getKey(event.getItemStack().getItem()).getNamespace().equals(Reference.MOD_ID)).process(event -> {
            if (Calendar.getInstance().get(Calendar.DAY_OF_MONTH) == 1 && Calendar.getInstance().get(Calendar.MONTH) == Calendar.APRIL) {
                event.getToolTip().add(Component.literal(Component.translatable("text.industrialforegoing.proxy.client.alt_f4").getString()).withStyle(ChatFormatting.DARK_AQUA));
            }
        }).subscribe();

    }

    private record InfinityTierTint() implements ItemTintSource {
        private static final MapCodec<InfinityTierTint> CODEC = MapCodec.unit(new InfinityTierTint());

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity owner) {
            return ARGB.opaque(InfinityTier.getTierBraquet(ItemInfinity.getPowerFromStack(stack)).getLeft().getTextureColor());
        }

        @Override
        public MapCodec<? extends ItemTintSource> type() {
            return CODEC;
        }
    }

    private record ImprisonedMobTint(int layer) implements ItemTintSource {
        private static final MapCodec<ImprisonedMobTint> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(Codec.intRange(1, 3).fieldOf("layer").forGetter(ImprisonedMobTint::layer)).apply(instance, ImprisonedMobTint::new));

        @Override
        public int calculate(ItemStack stack, ClientLevel level, LivingEntity owner) {
            if (!(stack.getItem() instanceof MobImprisonmentToolItem tool) || !tool.containsEntity(stack))
                return 0xFF636363;
            var id = Identifier.tryParse(tool.getID(stack));
            var entity = id == null ? null : BuiltInRegistries.ENTITY_TYPE.getValue(id);
            if (entity == null) return 0xFF636363;
            if (layer == 3) return tool.isBlacklisted(entity) ? 0xFFDB201A : 0xFF636363;
            var egg = SpawnEggItem.byId(entity);
            if (egg.isEmpty()) return 0xFF636363;
            int color = ItemStackUtils.getColor(egg.get().value().getDefaultInstance());
            return layer == 1 ? color : ARGB.scaleRGB(color, 0.6F);
        }

        @Override
        public MapCodec<? extends ItemTintSource> type() {
            return CODEC;
        }
    }

}
