package industrialnexus.extremereactors.machine;

import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** An energy buffer that also keeps the fractions of FE that generators make. */
public class EnergyStore extends SnapshotJournal<Long> {
    private long amount;
    private double fraction;
    private long capacity;
    /** Totals since they were last read, for the display. */
    public long inserted;
    public long extracted;

    public long amount() {
        return amount;
    }

    public long capacity() {
        return capacity;
    }

    public void setCapacity(long capacity) {
        this.capacity = Math.max(0, capacity);
        amount = Math.min(amount, this.capacity);
    }

    public void set(long amount) {
        this.amount = Math.clamp(amount, 0, capacity);
    }

    /** Adds generated energy; what does not fit is lost. */
    public void generate(double energy) {
        if (energy > 0 && Double.isFinite(energy)) {
            double total = energy + fraction;
            long whole = (long) total;
            fraction = total - whole;
            amount += Math.min(whole, capacity - amount);
        }
    }

    /** @return whether there was enough */
    public boolean consume(long energy) {
        if (amount < energy) {
            return false;
        }
        amount -= energy;
        return true;
    }

    public double fill() {
        return capacity == 0 ? 0 : (double) amount / capacity;
    }

    @Override
    protected Long createSnapshot() {
        return amount;
    }

    @Override
    protected void revertToSnapshot(Long snapshot) {
        amount = snapshot;
    }

    @Override
    protected void onRootCommit(Long before) {
        if (amount > before) {
            inserted += amount - before;
        } else {
            extracted += before - amount;
        }
    }

    /** A view for one port. */
    public EnergyHandler access(int maxInsert, int maxExtract) {
        return new EnergyHandler() {
            @Override
            public long getAmountAsLong() {
                return amount;
            }

            @Override
            public long getCapacityAsLong() {
                return capacity;
            }

            @Override
            public int insert(int wanted, TransactionContext transaction) {
                TransferPreconditions.checkNonNegative(wanted);
                int moved = (int) Math.min(Math.min(wanted, maxInsert), capacity - amount);
                if (moved > 0) {
                    updateSnapshots(transaction);
                    amount += moved;
                }
                return moved;
            }

            @Override
            public int extract(int wanted, TransactionContext transaction) {
                TransferPreconditions.checkNonNegative(wanted);
                int moved = (int) Math.min(Math.min(wanted, maxExtract), amount);
                if (moved > 0) {
                    updateSnapshots(transaction);
                    amount -= moved;
                }
                return moved;
            }
        };
    }
}
