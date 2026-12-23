package industrialnexus.extremereactors.computer;

import dan200.computercraft.api.peripheral.PeripheralLookup;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.PartType;
import industrialnexus.neo.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Only loaded when ComputerCraft is installed. */
public final class ComputerCraft {
    private ComputerCraft() {
    }

    public static void capabilities(RegisterCapabilitiesEvent event) {
        PeripheralLookup.get().registerForBlockEntity((part, side) -> new MachinePeripheral(part), Content.entityType(PartType.COMPUTER_PORT));
    }
}
