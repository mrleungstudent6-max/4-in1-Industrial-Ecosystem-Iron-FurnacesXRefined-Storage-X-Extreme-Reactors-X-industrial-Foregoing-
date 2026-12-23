package industrialnexus.neo.neoforge.client.extensions.common;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import industrialnexus.neo.neoforge.fluids.FluidType;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;

public final class RegisterClientExtensionsEvent extends Event implements IModBusEvent {
    public static final Map<FluidType, IClientFluidTypeExtensions> FLUIDS = new HashMap<>();
    public static final Map<Item, IClientItemExtensions> ITEMS = new HashMap<>();

    public void registerFluidType(IClientFluidTypeExtensions extensions, FluidType... types) { for (FluidType type : types) FLUIDS.put(type, extensions); }
    public void registerItem(IClientItemExtensions extensions, Item... items) { for (Item item : items) ITEMS.put(item, extensions); }
}
