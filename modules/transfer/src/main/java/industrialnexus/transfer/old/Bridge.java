// Written for Industrial Nexus (2026-12).
package industrialnexus.transfer.old;

import industrialnexus.transfer.Capabilities;
import industrialnexus.transfer.ResourceHandler;
import industrialnexus.transfer.access.ItemAccess;
import industrialnexus.transfer.energy.EnergyHandler;
import industrialnexus.transfer.fluid.FluidResource;
import industrialnexus.transfer.item.ItemResource;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jspecify.annotations.Nullable;

/**
 * This version of NeoForge has the older interfaces for items, fluids and energy, and the bundled mods use the newer ones.
 * Whatever has a storage of one sort gets one of the other sort as well.
 */
@Mod("industrialnexus_transfer")
public final class Bridge {
    /** All mods have registered theirs by then. */
    public Bridge(IEventBus bus) {
        bus.addListener(EventPriority.LOWEST, RegisterCapabilitiesEvent.class, Bridge::register);
        industrialnexus.transfer.recipes.RecipeSync.init(bus);
    }

    private static void register(RegisterCapabilitiesEvent event) {
        for (Block block : BuiltInRegistries.BLOCK) {
            block(event, block, Capabilities.Item.BLOCK, ItemHandler.BLOCK, Exposed::items, Bridge::items);
            block(event, block, Capabilities.Fluid.BLOCK, FluidHandler.BLOCK, Exposed::fluids, Bridge::fluids);
            block(event, block, Capabilities.Energy.BLOCK, EnergyStorage.BLOCK, Exposed::energy, Bridge::energy);
        }
        for (Item item : BuiltInRegistries.ITEM) {
            item(event, item, Capabilities.Item.ITEM, ItemHandler.ITEM, Exposed::itemsOf, ForeignItem.Items::new);
            item(event, item, Capabilities.Fluid.ITEM, FluidHandler.ITEM, Exposed::fluidsOf, ForeignItem.Fluids::new);
            item(event, item, Capabilities.Energy.ITEM, EnergyStorage.ITEM, Exposed::energyOf, ForeignItem.Energy::new);
        }
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            entity(event, type, Capabilities.Item.ENTITY, ItemHandler.ENTITY, Exposed::items, Bridge::items);
            entity(event, type, Capabilities.Item.ENTITY_AUTOMATION, ItemHandler.ENTITY_AUTOMATION, Exposed::items, Bridge::items);
            entity(event, type, Capabilities.Fluid.ENTITY, FluidHandler.ENTITY, Exposed::fluids, Bridge::fluids);
            entity(event, type, Capabilities.Energy.ENTITY, EnergyStorage.ENTITY, Exposed::energy, Bridge::energy);
        }
    }

    @SuppressWarnings("unchecked")
    private static @Nullable ResourceHandler<ItemResource> items(net.neoforged.neoforge.items.@Nullable IItemHandler handler) { return handler == null ? null : (ResourceHandler<ItemResource>) Foreign.of(handler, Foreign.Items::new); }

    @SuppressWarnings("unchecked")
    private static @Nullable ResourceHandler<FluidResource> fluids(net.neoforged.neoforge.fluids.capability.@Nullable IFluidHandler handler) { return handler == null ? null : (ResourceHandler<FluidResource>) Foreign.of(handler, Foreign.Fluids::new); }

    private static @Nullable EnergyHandler energy(net.neoforged.neoforge.energy.@Nullable IEnergyStorage storage) { return storage == null ? null : (EnergyHandler) Foreign.of(storage, Foreign.Energy::new); }

    private static <A, B, C> void block(RegisterCapabilitiesEvent event, Block block, BlockCapability<A, C> ours, BlockCapability<B, C> old, Function<@Nullable A, @Nullable B> out, Function<@Nullable B, @Nullable A> in) {
        boolean has = event.isBlockRegistered(ours, block), hasOld = event.isBlockRegistered(old, block);
        if (has && !hasOld) event.registerBlock(old, (level, pos, state, entity, side) -> out.apply(level.getCapability(ours, pos, state, entity, side)), block);
        if (hasOld && !has) event.registerBlock(ours, (level, pos, state, entity, side) -> in.apply(level.getCapability(old, pos, state, entity, side)), block);
    }

    private static <A, B> void item(RegisterCapabilitiesEvent event, Item item, ItemCapability<A, ItemAccess> ours, ItemCapability<B, @Nullable Void> old, Function<ItemStack, @Nullable B> out, Function<ItemAccess, A> in) {
        boolean has = event.isItemRegistered(ours, item), hasOld = event.isItemRegistered(old, item);
        if (has && !hasOld) event.registerItem(old, (stack, context) -> out.apply(stack), item);
        if (hasOld && !has) event.registerItem(ours, (stack, access) -> stack.copyWithCount(1).getCapability(old) == null ? null : in.apply(access), item);
    }

    private static <A, B, C> void entity(RegisterCapabilitiesEvent event, EntityType<?> type, EntityCapability<A, C> ours, EntityCapability<B, C> old, Function<@Nullable A, @Nullable B> out, Function<@Nullable B, @Nullable A> in) {
        boolean has = event.isEntityRegistered(ours, type), hasOld = event.isEntityRegistered(old, type);
        if (has && !hasOld) event.registerEntity(old, type, (entity, context) -> out.apply(entity.getCapability(ours, context)));
        if (hasOld && !has) event.registerEntity(ours, type, (entity, context) -> in.apply(entity.getCapability(old, context)));
    }
}
