package industrialnexus.extremereactors.computer;

import dan200.computercraft.api.ForgeComputerCraftAPI;
import industrialnexus.extremereactors.entity.ComputerPortEntity;
import industrialnexus.neo.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.common.util.LazyOptional;

/** Only loaded when ComputerCraft is installed. */
public final class ComputerCraft {
    private ComputerCraft() {
    }

    public static void capabilities(RegisterCapabilitiesEvent event) {
        ForgeComputerCraftAPI.registerPeripheralProvider((level, pos, side) ->
                level.getBlockEntity(pos) instanceof ComputerPortEntity part ? LazyOptional.of(() -> new MachinePeripheral(part)) : LazyOptional.empty());
    }
}
