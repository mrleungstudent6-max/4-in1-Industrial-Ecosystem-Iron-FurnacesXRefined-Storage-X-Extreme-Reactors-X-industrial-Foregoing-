package industrialnexus.extremereactors.entity;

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
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

/** Holds a fluid for the reprocessor or fluidizer to use. */
public class FluidInjectorEntity extends PartEntity {
    private final Tank tank;
    private @Nullable BlockCapabilityCache<ResourceHandler<FluidResource>, Direction> outside;

    public FluidInjectorEntity(BlockPos pos, BlockState state) {
        super(pos, state);
        tank = new Tank(part.kind() == Kind.REPROCESSOR ? 5000 : 8000, this::accepts) {
            @Override
            protected void onContentsChanged(int index, FluidStack previous) {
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
        return tank.getResource(0).toStack(tank.amount());
    }

    @Override
    public ResourceHandler<FluidResource> fluidHandler() {
        return new PortAccess<>(tank, true, false);
    }

    @Override
    public void assembled() {
        outside = BlockCapabilityCache.create(Capabilities.Fluid.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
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
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        tank.serialize(output.child("tank"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("tank").ifPresent(tank::deserialize);
    }
}
