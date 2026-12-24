package industrialnexus.oldest;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

/** Newer versions of Forge have all of these in one place. */
public final class ForgeCapabilities {
    public static final Capability<IEnergyStorage> ENERGY = CapabilityEnergy.ENERGY;
    public static final Capability<IFluidHandler> FLUID_HANDLER = CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY;
    public static final Capability<IFluidHandlerItem> FLUID_HANDLER_ITEM = CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY;
    public static final Capability<IItemHandler> ITEM_HANDLER = CapabilityItemHandler.ITEM_HANDLER_CAPABILITY;

    private ForgeCapabilities() {}
}
