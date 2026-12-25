package industrialnexus.neo.fabric;

import industrialnexus.neo.neoforge.capabilities.BlockCapability;
import industrialnexus.neo.neoforge.capabilities.Capabilities;
import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import industrialnexus.neo.neoforge.common.NeoForgeMod;
import industrialnexus.neo.neoforge.network.handling.IPayloadContext;
import industrialnexus.neo.neoforge.network.handling.IPayloadHandler;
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
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.MilkBucketItem;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import industrialnexus.neo.neoforge.client.model.data.ModelData;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import team.reborn.energy.api.EnergyStorage;

public final class FabricPlatform implements Platform {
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

    @Override
    public <T extends CustomPacketPayload> void registerPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                @Nullable IPayloadHandler<T> onServer, @Nullable IPayloadHandler<T> onClient) {
        if (onServer != null) {
            PayloadTypeRegistry.playC2S().register(type, codec);
            ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) ->
                    onServer.handle(payload, new Context(context.player(), PacketFlow.SERVERBOUND, context.responseSender()::sendPacket)));
        }
        if (onClient != null) {
            PayloadTypeRegistry.playS2C().register(type, codec);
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
        if ((Object) capability == Capabilities.ItemHandler.BLOCK) {
            var storage = ItemStorage.SIDED.find(level, pos, state, entity, side);
            return storage == null ? null : (T) new Items.Foreign(storage);
        }
        if ((Object) capability == Capabilities.FluidHandler.BLOCK) {
            var storage = FluidStorage.SIDED.find(level, pos, state, entity, side);
            return storage == null ? null : (T) new Fluids.Foreign(storage);
        }
        if ((Object) capability == Capabilities.EnergyStorage.BLOCK) {
            var storage = EnergyStorage.SIDED.find(level, pos, state, entity, side);
            return storage == null ? null : (T) new Energy.Foreign(storage);
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T, C> @Nullable T findItem(ItemCapability<T, C> capability, ItemStack stack, C context) {
        if ((Object) capability == Capabilities.FluidHandler.ITEM) return (T) Fluids.ForeignItem.of(stack);
        if ((Object) capability == Capabilities.EnergyStorage.ITEM) return (T) Energy.ofItem(stack);
        return null;
    }

    @Override
    public void exposeCapabilities() {
        // Vanilla's milk is not a fluid, so Fabric does not know its bucket.
        FluidStorage.combinedItemApiProvider(net.minecraft.world.item.Items.BUCKET).register(context -> new EmptyItemFluidStorage(context, net.minecraft.world.item.Items.MILK_BUCKET, NeoForgeMod.MILK.get(), FluidConstants.BUCKET));
        FluidStorage.combinedItemApiProvider(net.minecraft.world.item.Items.MILK_BUCKET).register(context -> new FullItemFluidStorage(context, net.minecraft.world.item.Items.BUCKET, FluidVariant.of(NeoForgeMod.MILK.get()), FluidConstants.BUCKET));
        for (Block block : Capabilities.ItemHandler.BLOCK.providedBlocks()) ItemStorage.SIDED.registerForBlocks((level, pos, state, entity, side) -> {
            var handler = Capabilities.ItemHandler.BLOCK.getCapability(level, pos, state, entity, side);
            return handler == null ? null : Items.expose(handler);
        }, block);
        for (Block block : Capabilities.FluidHandler.BLOCK.providedBlocks()) FluidStorage.SIDED.registerForBlocks((level, pos, state, entity, side) -> {
            var handler = Capabilities.FluidHandler.BLOCK.getCapability(level, pos, state, entity, side);
            return handler == null ? null : Fluids.expose(handler);
        }, block);
        for (Block block : Capabilities.EnergyStorage.BLOCK.providedBlocks()) EnergyStorage.SIDED.registerForBlocks((level, pos, state, entity, side) -> {
            var storage = Capabilities.EnergyStorage.BLOCK.getCapability(level, pos, state, entity, side);
            return storage == null ? null : Energy.expose(storage);
        }, block);
        for (Item item : Capabilities.FluidHandler.ITEM.providedItems()) if (!(item instanceof BucketItem || item instanceof MilkBucketItem)) FluidStorage.ITEM.registerForItems((stack, context) ->
                Capabilities.FluidHandler.ITEM.getCapability(stack, null) == null ? null : new Fluids.ExposedItem(context, s -> Capabilities.FluidHandler.ITEM.getCapability(s, null)), item);
        for (Item item : Capabilities.EnergyStorage.ITEM.providedItems()) EnergyStorage.ITEM.registerForItems((stack, context) ->
                Capabilities.EnergyStorage.ITEM.getCapability(stack, null) == null ? null : new Energy.ExposedItem(context, s -> Capabilities.EnergyStorage.ITEM.getCapability(s, null)), item);
    }

    @Override
    public ItemStack remainder(ItemStack stack) {
        try {
            return stack.getRecipeRemainder();
        } catch (NoSuchMethodError e) {
            // The Fabric API for Minecraft 1.19 does not know remainders that depend on the stack.
            var remainder = stack.getItem().getCraftingRemainingItem();
            return remainder == null ? ItemStack.EMPTY : new ItemStack(remainder);
        }
    }

    @Override
    public int burnTime(ItemStack stack) { return AbstractFurnaceBlockEntity.getFuel().getOrDefault(stack.getItem(), 0); }

    @Override
    public ModelData modelData(BlockGetter level, BlockPos pos) { return level.getBlockEntityRenderData(pos) instanceof ModelData data ? data : ModelData.EMPTY; }
}
