package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.capabilities.BlockCapability;
import industrialnexus.neo.neoforge.capabilities.Capabilities;
import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import industrialnexus.neo.neoforge.common.NeoForgeMod;
import industrialnexus.neo.neoforge.model.data.ModelData;
import industrialnexus.neo.neoforge.network.handling.IPayloadContext;
import industrialnexus.neo.neoforge.network.handling.IPayloadHandler;
import industrialnexus.neo.neoforge.transfer.ResourceHandler;
import industrialnexus.neo.neoforge.transfer.access.ItemAccess;
import industrialnexus.neo.neoforge.transfer.energy.EnergyHandler;
import industrialnexus.neo.neoforge.transfer.fluid.FluidResource;
import industrialnexus.neo.neoforge.transfer.item.ItemResource;
import industrialnexus.neo.platform.Platform;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.EmptyItemFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.FullItemFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModDependency;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public final class FabricPlatform implements Platform {
    private static final int MAX_PACKET = 8 << 20;
    private final FabricLoader loader = FabricLoader.getInstance();

    @Override
    public boolean isClient() { return loader.getEnvironmentType() == EnvType.CLIENT; }

    @Override
    public boolean isDevelopment() { return loader.isDevelopmentEnvironment(); }

    @Override
    public Path configDir() { return loader.getConfigDir(); }

    @Override
    public Path gameDir() { return loader.getGameDir(); }

    @Override
    public List<ModInfo> mods() {
        Map<String, ModInfo> sorted = new LinkedHashMap<>();
        for (ModContainer mod : loader.getAllMods()) add(mod, sorted);
        return List.copyOf(sorted.values());
    }

    /** Mods come after those that they need. */
    private void add(ModContainer mod, Map<String, ModInfo> sorted) {
        var data = mod.getMetadata();
        if (sorted.containsKey(data.getId()) || isOff(data.getId())) return;
        boolean nexus = data.getDependencies().stream().anyMatch(d -> d.getModId().equals("industrialnexus_compat"));
        if (nexus) for (ModDependency need : data.getDependencies()) {
            if (need.getKind() == ModDependency.Kind.DEPENDS) loader.getModContainer(need.getModId()).filter(m -> m != mod).ifPresent(m -> add(m, sorted));
        }
        String authors = data.getAuthors().stream().map(p -> p.getName()).collect(Collectors.joining(", "));
        sorted.put(data.getId(), new ModInfo(data.getId(), data.getName(), data.getVersion().getFriendlyString(), mod.getRootPaths(), authors, nexus));
    }

    @Override
    public boolean isModLoaded(String id) { return loader.isModLoaded(id) && !isOff(id); }

    /** The core of the bundle puts the modules that are switched off here. */
    private boolean isOff(String id) { return loader.getObjectShare().get("industrialnexus:disabled") instanceof java.util.Set<?> off && off.contains(id); }

    record Context(Player player, PacketFlow flow, java.util.function.Consumer<CustomPacketPayload> sender) implements IPayloadContext {
        @Override
        public void reply(CustomPacketPayload payload) { sender.accept(payload); }
    }

    private static <T extends CustomPacketPayload> void register(PayloadTypeRegistry<RegistryFriendlyByteBuf> registry, CustomPacketPayload.Type<T> type,
                                                                 StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        try {
            registry.registerLarge(type, codec, MAX_PACKET);
        } catch (NoSuchMethodError e) { // The Fabric API for Minecraft 1.21.6 and 1.21.7 has no larger packets.
            registry.register(type, codec);
        }
    }

    @Override
    public <T extends CustomPacketPayload> void registerPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                @Nullable IPayloadHandler<T> onServer, @Nullable IPayloadHandler<T> onClient) {
        if (onServer != null) {
            register(PayloadTypeRegistry.playC2S(), type, codec);
            ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                    onServer.handle(payload, new Context(context.player(), PacketFlow.SERVERBOUND, context.responseSender()::sendPacket)));
        }
        if (onClient != null) {
            register(PayloadTypeRegistry.playS2C(), type, codec);
            if (isClient()) industrialnexus.neo.fabric.client.ClientNetwork.receive(type, onClient);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> void registerRegistry(Registry<T> registry, boolean synced) {
        var builder = FabricRegistryBuilder.from((WritableRegistry<T>) registry);
        if (synced) builder.attribute(RegistryAttribute.SYNCED);
        builder.buildAndRegister();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T, C> @Nullable T findBlock(BlockCapability<T, C> capability, Level level, BlockPos pos, BlockState state, @Nullable BlockEntity entity, C context) {
        Direction side = context instanceof Direction d ? d : null;
        if ((Object) capability == Capabilities.Item.BLOCK) {
            var storage = ItemStorage.SIDED.find(level, pos, state, entity, side);
            return storage == null ? null : (T) new StorageHandler<>(storage, Kind.ITEM);
        }
        if ((Object) capability == Capabilities.Fluid.BLOCK) {
            var storage = FluidStorage.SIDED.find(level, pos, state, entity, side);
            return storage == null ? null : (T) new StorageHandler<>(storage, Kind.FLUID);
        }
        if ((Object) capability == Capabilities.Energy.BLOCK) {
            var storage = EnergyStorage.SIDED.find(level, pos, state, entity, side);
            return storage == null ? null : (T) new Energy.Handler(storage);
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T, C> @Nullable T findItem(ItemCapability<T, C> capability, ItemStack stack, C context) {
        if (!(context instanceof ItemAccess access)) return null;
        var place = new ItemContexts.Context(access);
        if ((Object) capability == Capabilities.Item.ITEM) {
            var storage = ItemStorage.ITEM.find(stack, place);
            return storage == null ? null : (T) new StorageHandler<>(storage, Kind.ITEM);
        }
        if ((Object) capability == Capabilities.Fluid.ITEM) {
            var storage = FluidStorage.ITEM.find(stack, place);
            return storage == null ? null : (T) new StorageHandler<>(storage, Kind.FLUID);
        }
        if ((Object) capability == Capabilities.Energy.ITEM) {
            var storage = EnergyStorage.ITEM.find(stack, place);
            return storage == null ? null : (T) new Energy.Handler(storage);
        }
        return null;
    }

    private static Block[] blocks(BlockCapability<?, ?> capability) { return capability.providedBlocks().toArray(Block[]::new); }

    private static Item[] items(ItemCapability<?, ?> capability) { return capability.providedItems().toArray(Item[]::new); }

    @Override
    public void exposeCapabilities() {
        // Vanilla's milk is not a fluid, so Fabric does not know its bucket.
        FluidStorage.combinedItemApiProvider(Items.BUCKET).register(context -> new EmptyItemFluidStorage(context, Items.MILK_BUCKET, NeoForgeMod.MILK.get(), FluidConstants.BUCKET));
        FluidStorage.combinedItemApiProvider(Items.MILK_BUCKET).register(context -> new FullItemFluidStorage(context, Items.BUCKET, FluidVariant.of(NeoForgeMod.MILK.get()), FluidConstants.BUCKET));
        if (!Capabilities.Item.BLOCK.providedBlocks().isEmpty()) ItemStorage.SIDED.registerForBlocks((level, pos, state, entity, side) -> {
            ResourceHandler<ItemResource> handler = Capabilities.Item.BLOCK.getCapability(level, pos, state, entity, side);
            return handler == null ? null : new HandlerStorage<>(handler, Kind.ITEM);
        }, blocks(Capabilities.Item.BLOCK));
        if (!Capabilities.Fluid.BLOCK.providedBlocks().isEmpty()) FluidStorage.SIDED.registerForBlocks((level, pos, state, entity, side) -> {
            ResourceHandler<FluidResource> handler = Capabilities.Fluid.BLOCK.getCapability(level, pos, state, entity, side);
            return handler == null ? null : new HandlerStorage<>(handler, Kind.FLUID);
        }, blocks(Capabilities.Fluid.BLOCK));
        if (!Capabilities.Energy.BLOCK.providedBlocks().isEmpty()) EnergyStorage.SIDED.registerForBlocks((level, pos, state, entity, side) -> {
            EnergyHandler handler = Capabilities.Energy.BLOCK.getCapability(level, pos, state, entity, side);
            return handler == null ? null : new Energy.Storage(handler);
        }, blocks(Capabilities.Energy.BLOCK));
        if (!Capabilities.Item.ITEM.providedItems().isEmpty()) ItemStorage.ITEM.registerForItems((stack, context) -> {
            ResourceHandler<ItemResource> handler = Capabilities.Item.ITEM.getCapability(stack, new ItemContexts.Access(context));
            return handler == null ? null : new HandlerStorage<>(handler, Kind.ITEM);
        }, items(Capabilities.Item.ITEM));
        if (!Capabilities.Fluid.ITEM.providedItems().isEmpty()) FluidStorage.ITEM.registerForItems((stack, context) -> {
            ResourceHandler<FluidResource> handler = Capabilities.Fluid.ITEM.getCapability(stack, new ItemContexts.Access(context));
            return handler == null ? null : new HandlerStorage<>(handler, Kind.FLUID);
        }, items(Capabilities.Fluid.ITEM));
        if (!Capabilities.Energy.ITEM.providedItems().isEmpty()) EnergyStorage.ITEM.registerForItems((stack, context) -> {
            EnergyHandler handler = Capabilities.Energy.ITEM.getCapability(stack, new ItemContexts.Access(context));
            return handler == null ? null : new Energy.Storage(handler);
        }, items(Capabilities.Energy.ITEM));
    }

    @Override
    public ModelData modelData(BlockGetter level, BlockPos pos) { return level.getBlockEntityRenderData(pos) instanceof ModelData data ? data : ModelData.EMPTY; }
}
