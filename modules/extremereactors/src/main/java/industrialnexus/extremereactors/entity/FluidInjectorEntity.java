package industrialnexus.extremereactors.entity;

import net.minecraft.core.HolderLookup;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.Kind;
import industrialnexus.extremereactors.machine.PortAccess;
import industrialnexus.extremereactors.machine.Tank;
import industrialnexus.extremereactors.recipe.MachineRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/** Holds a fluid for the reprocessor or fluidizer to use. */
public class FluidInjectorEntity extends PartEntity {
    private final Tank tank;
    private @Nullable BlockCapabilityCache<IFluidHandler, Direction> outside;

    public FluidInjectorEntity(BlockPos pos, BlockState state) {
        super(pos, state);
        tank = new Tank(part.kind() == Kind.REPROCESSOR ? 5000 : 8000, this::accepts) {
            @Override
            protected void onContentsChanged() {
                save();
            }
        };
    }

    private boolean accepts(Fluid fluid) {
        if (!(level instanceof ServerLevel server)) {
            return false;
        }
        FluidStack stack = new FluidStack(fluid, 1000);
        if (part.kind() == Kind.REPROCESSOR) {
            return MachineRecipe.all(server, Content.REPROCESSOR_RECIPE.get()).stream().anyMatch(r -> r.fluid().ingredient().test(stack));
        }
        return MachineRecipe.all(server, Content.FLUIDIZER_FLUID_MIX_RECIPE.get()).stream()
                .anyMatch(r -> r.ingredient1().ingredient().test(stack) || r.ingredient2().ingredient().test(stack));
    }

    public Tank tank() {
        return tank;
    }

    public FluidStack stack() {
        return tank.getFluid();
    }

    @Override
    public IFluidHandler fluidHandler() {
        return new PortAccess.Fluids(tank, true, false);
    }

    @Override
    public void assembled() {
        outside = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
        showLinked(outside.getCapability() != null);
    }

    @Override
    public void detach() {
        super.detach();
        outside = null;
    }

    @Override
    public void serverTick() {
        if (outside != null && machine().age() % 20 == 0) {
            showLinked(outside.getCapability() != null);
        }
    }

    @Override
    public boolean hasMenu() {
        return true;
    }

    @Override
    public void gui(CompoundTag tag) {
        tank.gui(tag, "tank");
    }

    @Override
    public void action(ServerPlayer player, String action, int value, String text) {
        if (action.equals("void")) {
            tank.clear();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        output.put("tank", tank.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        tank.deserializeNBT(registries, input.getCompound("tank"));
    }
}
