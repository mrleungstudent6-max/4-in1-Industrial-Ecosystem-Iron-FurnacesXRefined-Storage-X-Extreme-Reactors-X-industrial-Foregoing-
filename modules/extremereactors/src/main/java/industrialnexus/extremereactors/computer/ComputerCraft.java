package industrialnexus.extremereactors.computer;

import dan200.computercraft.api.peripheral.PeripheralCapability;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Only loaded when ComputerCraft is installed. */
public final class ComputerCraft {
    private ComputerCraft() {
    }

    public static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(PeripheralCapability.get(), Content.entityType(PartType.COMPUTER_PORT), (part, side) -> new MachinePeripheral(part));
    }
}
