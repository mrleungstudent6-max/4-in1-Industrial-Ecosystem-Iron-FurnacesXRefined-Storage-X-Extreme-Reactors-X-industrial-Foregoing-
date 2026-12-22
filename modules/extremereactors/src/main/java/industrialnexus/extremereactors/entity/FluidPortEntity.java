package industrialnexus.extremereactors.entity;

import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.machine.Fluidizer;
import industrialnexus.extremereactors.machine.FluidUser;
import industrialnexus.extremereactors.machine.PortAccess;
import industrialnexus.extremereactors.machine.Tank;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jspecify.annotations.Nullable;

/** Connects the tanks of a reactor or turbine, or the output tank of a fluidizer, to the outside. */
public class FluidPortEntity extends PartEntity {
    private static final int PER_TICK = 50_000;
    private @Nullable BlockCapabilityCache<ResourceHandler<FluidResource>, Direction> outside;

    public FluidPortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    private boolean gives() {
        return isOutput() || type() == PartType.OUTPUT_PORT;
    }

    private @Nullable Tank tank() {
        if (machine() instanceof Fluidizer fluidizer) {
            return fluidizer.output();
        }
        return machine() instanceof FluidUser user ? gives() ? user.fluidOut() : user.fluidIn() : null;
    }

    @Override
    public @Nullable ResourceHandler<FluidResource> fluidHandler() {
        Tank tank = tank();
        return tank == null ? null : new PortAccess<>(tank, !gives(), gives());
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
        if (outside == null) {
            return;
        }
        ResourceHandler<FluidResource> other = outside.getCapability();
        if (machine().age() % 20 == 0) {
            showLinked(other != null);
        }
        Tank tank = tank();
        if (other == null || tank == null || type() == PartType.FLUID_PORT) {
            return;
        }
        if (gives()) {
            if (tank.amount() > 0) {
                ResourceHandlerUtil.move(tank, other, r -> true, PER_TICK, null);
            }
        } else if (tank.space() > 0) {
            ResourceHandlerUtil.move(other, tank, r -> tank.isValid(0, r), Math.min(PER_TICK, tank.space()), null);
        }
    }

    @Override
    public boolean hasMenu() {
        return true;
    }

    @Override
    public void gui(CompoundTag tag) {
        super.gui(tag);
        Tank tank = tank();
        if (tank != null) {
            tank.gui(tag, "tank");
        }
    }
}
