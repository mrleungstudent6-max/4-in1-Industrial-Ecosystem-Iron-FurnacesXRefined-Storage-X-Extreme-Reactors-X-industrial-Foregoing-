package industrialnexus.extremereactors.machine;

import industrialnexus.extremereactors.Config;
import industrialnexus.extremereactors.PartType;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.entity.PowerPortEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/** A very large battery. Its ports only work while it is switched on. */
public class Energizer extends Machine {
    /** With the largest inside, 30 by 30 by 30 cells, this fills a long. */
    private static final long PER_CELL = Long.MAX_VALUE / 27_000;

    private final EnergyStore energy = new EnergyStore();
    private double averageIn;
    private double averageOut;
    private long lastIn;
    private long lastOut;

    @Override
    protected int maxSide() {
        return Config.ENERGIZER_SIZE.get();
    }

    @Override
    protected int maxHeight() {
        return Config.ENERGIZER_HEIGHT.get();
    }

    @Override
    protected void checkInside(BlockPos pos, BlockState state, @Nullable PartBlock part) throws Problem {
        if (part == null) {
            throw new Problem(pos, key("invalid_block_for_interior"), Problem.name(state.getBlock()));
        }
    }

    @Override
    protected void checkWhole() throws Problem {
        if (count(PartType.CONTROLLER) == 0) {
            throw new Problem(null, key("too_few_controllers"));
        }
    }

    @Override
    protected void prepare() {
        energy.setCapacity(PER_CELL * volume());
    }

    @Override
    public void setActive(boolean value) {
        boolean changed = value != active;
        super.setActive(value);
        if (changed) {
            parts.forEach(part -> level.invalidateCapabilities(part.getBlockPos()));
        }
    }

    @Override
    protected void tick() {
        if (active) {
            distributeEnergy(energy, parts.stream().filter(PowerPortEntity.class::isInstance).map(PowerPortEntity.class::cast).toList());
        }
        averageIn += (energy.inserted - averageIn) / 10;
        averageOut += (energy.extracted - averageOut) / 10;
        lastIn = energy.inserted;
        lastOut = energy.extracted;
        energy.inserted = energy.extracted = 0;
        if (age % 10 == 0) {
            showStatus();
        }
    }

    public long lastIn() {
        return lastIn;
    }

    public long lastOut() {
        return lastOut;
    }

    private void showStatus() {
        CompoundTag tag = new CompoundTag();
        tag.putLong("energy", energy.amount());
        tag.putLong("energy_capacity", energy.capacity());
        tag.putLong("in", Math.round(averageIn));
        tag.putLong("out", Math.round(averageOut));
        tag.putBoolean("active", active);
        parts(PartType.STATUS).forEach(display -> display.showClients(tag));
    }

    @Override
    public @Nullable EnergyStore energy() {
        return energy;
    }

    @Override
    public int chargeRate() {
        return active ? Integer.MAX_VALUE : 0;
    }

    @Override
    public void gui(CompoundTag tag) {
        tag.putLong("energy", energy.amount());
        tag.putLong("energy_capacity", energy.capacity());
        tag.putDouble("in", averageIn);
        tag.putDouble("out", averageOut);
        tag.putInt("cells", volume());
        tag.putInt("ports", (int) parts.stream().filter(PowerPortEntity.class::isInstance).count());
    }

    @Override
    protected void save(ValueOutput output) {
        output.putLong("energy", energy.amount());
    }

    @Override
    protected void load(ValueInput input) {
        energy.set(input.getLongOr("energy", 0));
    }
}
