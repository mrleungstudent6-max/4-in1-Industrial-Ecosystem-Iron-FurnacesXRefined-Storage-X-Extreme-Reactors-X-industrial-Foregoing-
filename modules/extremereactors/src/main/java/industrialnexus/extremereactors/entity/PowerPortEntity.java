package industrialnexus.extremereactors.entity;

import industrialnexus.extremereactors.Kind;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.machine.EnergyStore;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

/** Moves energy into or out of a machine. Active ports push it into the block outside. */
public class PowerPortEntity extends PartEntity {
    private @Nullable BlockCapabilityCache<EnergyHandler, Direction> outside;

    public PowerPortEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    private int limit() {
        return part.kind() == Kind.ENERGIZER ? Integer.MAX_VALUE : part.tier().maxExtract;
    }

    /** Generators only give energy, energizer ports do either, and the other machines only take it. */
    private boolean gives() {
        return part.kind().tiered() || part.kind() == Kind.ENERGIZER && isOutput();
    }

    @Override
    public @Nullable EnergyHandler energyHandler() {
        EnergyStore energy = machine() == null ? null : machine().energy();
        if (energy == null) {
            return null;
        }
        if (part.kind() == Kind.ENERGIZER && !machine().active()) {
            return energy.access(0, 0);
        }
        return gives() ? energy.access(0, limit()) : energy.access(Integer.MAX_VALUE, 0);
    }

    @Override
    public void assembled() {
        outside = BlockCapabilityCache.create(Capabilities.Energy.BLOCK, server(), worldPosition.relative(facing()), facing().getOpposite());
        showLinked(outside.getCapability() != null);
    }

    @Override
    public void detach() {
        super.detach();
        outside = null;
    }

    @Override
    public void serverTick() {
        if (machine().age() % 20 == 0 && outside != null) {
            showLinked(outside.getCapability() != null);
        }
    }

    /** Whether energy can be pushed out here right now. */
    public boolean pushes() {
        return type() == PartType.POWER_PORT_ACTIVE && gives() && outside != null && outside.getCapability() != null;
    }

    public void push(EnergyStore energy, long max) {
        EnergyHandler target = outside == null ? null : outside.getCapability();
        if (target == null) {
            return;
        }
        int amount = (int) Math.min(Math.min(max, limit()), energy.amount());
        EnergyHandler source = energy.access(0, amount);
        try (Transaction transaction = Transaction.openRoot()) {
            int accepted = target.insert(amount, transaction);
            if (accepted > 0 && source.extract(accepted, transaction) == accepted) {
                transaction.commit();
            }
        }
    }

    @Override
    public boolean hasMenu() {
        return part.kind() == Kind.ENERGIZER;
    }

    @Override
    public void setOutput(boolean output) {
        super.setOutput(output);
    }
}
