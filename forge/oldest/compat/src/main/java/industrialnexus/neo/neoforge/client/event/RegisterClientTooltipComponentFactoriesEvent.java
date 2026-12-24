package industrialnexus.neo.neoforge.client.event;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import java.util.function.Function;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraftforge.client.MinecraftForgeClient;

public class RegisterClientTooltipComponentFactoriesEvent extends Event implements IModBusEvent {
    public <T extends TooltipComponent> void register(Class<T> type, Function<? super T, ? extends ClientTooltipComponent> factory) { MinecraftForgeClient.registerTooltipComponentFactory(type, factory); }
}
