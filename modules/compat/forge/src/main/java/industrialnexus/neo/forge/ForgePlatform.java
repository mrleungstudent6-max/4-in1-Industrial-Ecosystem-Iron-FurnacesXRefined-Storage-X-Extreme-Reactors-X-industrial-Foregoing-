package industrialnexus.neo.forge;

import industrialnexus.neo.neoforge.fluids.CauldronFluidContent;
import industrialnexus.neo.neoforge.fluids.capability.wrappers.CauldronWrapper;
import industrialnexus.neo.neoforge.capabilities.BlockCapability;
import industrialnexus.neo.neoforge.capabilities.Capabilities;
import industrialnexus.neo.neoforge.capabilities.CapabilityHooks;
import industrialnexus.neo.neoforge.capabilities.ItemCapability;
import industrialnexus.neo.neoforge.network.handling.IPayloadHandler;
import industrialnexus.neo.platform.Platform;
import java.nio.file.Path;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.forgespi.language.IModInfo;
import org.jetbrains.annotations.Nullable;

public final class ForgePlatform implements Platform {
    private static final Set<LazyOptional<?>> WATCHED = Collections.newSetFromMap(new WeakHashMap<>());

    @Override
    public boolean isClient() { return FMLEnvironment.dist.isClient(); }

    @Override
    public boolean isDevelopment() { return !FMLEnvironment.production; }

    @Override
    public Path configDir() { return FMLPaths.CONFIGDIR.get(); }

    @Override
    public Path gameDir() { return FMLPaths.GAMEDIR.get(); }

    @Override
    public List<ModInfo> mods() {
        Map<String, ModInfo> sorted = new LinkedHashMap<>();
        Map<String, IModInfo> all = new LinkedHashMap<>();
        for (IModInfo mod : LoadingModList.get().getMods()) all.put(mod.getModId(), mod);
        all.values().forEach(mod -> add(mod, all, sorted));
        return List.copyOf(sorted.values());
    }

    /** Mods come after those that they need. */
    private static void add(IModInfo mod, Map<String, IModInfo> all, Map<String, ModInfo> sorted) {
        if (sorted.containsKey(mod.getModId())) return;
        boolean nexus = mod.getDependencies().stream().anyMatch(d -> d.getModId().equals("industrialnexus_compat"));
        if (nexus) for (IModInfo.ModVersion need : mod.getDependencies()) {
            IModInfo other = all.get(need.getModId());
            if (need.isMandatory() && other != null && other != mod) add(other, all, sorted);
        }
        String authors = mod.getConfig().<String>getConfigElement(new String[]{"authors"}).orElse("");
        sorted.put(mod.getModId(), new ModInfo(mod.getModId(), mod.getDisplayName(), mod.getVersion().toString(), List.of(mod.getOwningFile().getFile().getSecureJar().getRootPath()), authors, nexus));
    }

    @Override
    public boolean isModLoaded(String id) { return LoadingModList.get().getModFileById(id) != null; }

    @Override
    public <T extends CustomPacketPayload> void registerPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                                                @Nullable IPayloadHandler<T> onServer, @Nullable IPayloadHandler<T> onClient) {
        Network.register(type, codec, onServer, onClient);
    }

    /** The bundled mods register the same content on both sides, so the numbers of the entries are the same without an exchange. */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T> void registerRegistry(Registry<T> registry, boolean synced) {
        MappedRegistry root = (MappedRegistry) BuiltInRegistries.REGISTRY;
        synchronized (root) {
            root.unfreeze();
            root.register((ResourceKey) registry.key(), registry, RegistrationInfo.BUILT_IN);
            root.freeze();
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T, C> @Nullable T findBlock(BlockCapability<T, C> capability, Level level, BlockPos pos, BlockState state, @Nullable BlockEntity entity, C context) {
        // Forge has nothing for cauldrons.
        if ((Object) capability == Capabilities.FluidHandler.BLOCK && CauldronFluidContent.getForBlock(state.getBlock()) != null) return (T) new CauldronWrapper(level, pos);
        if (entity == null) return null;
        Direction side = context instanceof Direction d ? d : null;
        if ((Object) capability == Capabilities.ItemHandler.BLOCK) {
            var handler = find(ForgeCapabilities.ITEM_HANDLER, level, pos, entity, side);
            return handler == null ? null : (T) new Foreign.Items(handler);
        }
        if ((Object) capability == Capabilities.FluidHandler.BLOCK) {
            var handler = find(ForgeCapabilities.FLUID_HANDLER, level, pos, entity, side);
            return handler == null ? null : (T) new Foreign.Fluids(handler);
        }
        if ((Object) capability == Capabilities.EnergyStorage.BLOCK) {
            var handler = find(ForgeCapabilities.ENERGY, level, pos, entity, side);
            return handler == null ? null : (T) new Foreign.Energy(handler);
        }
        return null;
    }

    private static <T> @Nullable T find(Capability<T> capability, Level level, BlockPos pos, BlockEntity entity, @Nullable Direction side) {
        LazyOptional<T> found = entity.getCapability(capability, side);
        if (!found.isPresent()) return null;
        // Who keeps what was found has to hear when it is gone.
        if (WATCHED.add(found)) {
            BlockPos place = pos.immutable();
            found.addListener(gone -> CapabilityHooks.invalidate(level, place));
        }
        return found.orElse(null);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T, C> @Nullable T findItem(ItemCapability<T, C> capability, ItemStack stack, C context) {
        try {
            return foreignItem(capability, stack);
        } catch (NoSuchMethodError e) {
            // Forge for Minecraft 1.21 has no capabilities of items, only that for 1.21.1.
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T, C> @Nullable T foreignItem(ItemCapability<T, C> capability, ItemStack stack) {
        if ((Object) capability == Capabilities.FluidHandler.ITEM) return (T) stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).map(Foreign.FluidItem::new).orElse(null);
        if ((Object) capability == Capabilities.EnergyStorage.ITEM) return (T) stack.getCapability(ForgeCapabilities.ENERGY).map(Foreign.Energy::new).orElse(null);
        if ((Object) capability == Capabilities.ItemHandler.ITEM) return (T) stack.getCapability(ForgeCapabilities.ITEM_HANDLER).map(Foreign.Items::new).orElse(null);
        return null;
    }

    @Override
    public void exposeCapabilities() { Exposed.init(); }

    @Override
    public ItemStack remainder(ItemStack stack) { return stack.getCraftingRemainingItem(); }

    @Override
    public int burnTime(ItemStack stack) { return net.minecraftforge.common.ForgeHooks.getBurnTime(stack, null); }

    @Override
    public net.minecraftforge.client.model.data.ModelData modelData(BlockGetter level, BlockPos pos) {
        var data = level.getModelDataManager() == null ? null : level.getModelDataManager().getAt(pos);
        return data == null ? net.minecraftforge.client.model.data.ModelData.EMPTY : data;
    }

    /** Forge tells the bundled items about enchantments without saying which ones they are. */
    public static net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> holder(net.minecraft.world.item.enchantment.Enchantment enchantment) {
        var server = industrialnexus.neo.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        var player = server == null && FMLEnvironment.dist.isClient() ? industrialnexus.neo.forge.client.ForgeClient.player() : null;
        var registries = server != null ? server.registryAccess() : player != null ? player.registryAccess() : null;
        return registries == null ? net.minecraft.core.Holder.direct(enchantment) : registries.registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).wrapAsHolder(enchantment);
    }
}
