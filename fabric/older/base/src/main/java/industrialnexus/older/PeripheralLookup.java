package industrialnexus.older;

import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.fabricmc.fabric.api.lookup.v1.block.BlockApiLookup;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/** Finds the peripherals of our own blocks for ComputerCraft. */
public final class PeripheralLookup {
    private static final BlockApiLookup<IPeripheral, Direction> LOOKUP = BlockApiLookup.get(new ResourceLocation("industrialnexus", "peripheral"), IPeripheral.class, Direction.class);

    static { ComputerCraftAPI.registerPeripheralProvider((level, pos, side) -> LOOKUP.find(level, pos, side)); }

    private PeripheralLookup() {}

    public static BlockApiLookup<IPeripheral, Direction> get() { return LOOKUP; }
}
