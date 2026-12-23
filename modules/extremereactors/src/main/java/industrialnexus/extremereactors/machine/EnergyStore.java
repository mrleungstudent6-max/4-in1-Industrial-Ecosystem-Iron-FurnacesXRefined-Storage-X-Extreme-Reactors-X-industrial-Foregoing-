package industrialnexus.extremereactors.machine;

import net.neoforged.neoforge.energy.IEnergyStorage;


/** An energy buffer that also keeps the fractions of FE that generators make. */
public class EnergyStore {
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

    /** A view for one port. */
    public IEnergyStorage access(int maxInsert, int maxExtract) {
        return new IEnergyStorage() {
            @Override
            public int getEnergyStored() {
                return (int) Math.min(Integer.MAX_VALUE, amount);
            }

            @Override
            public int getMaxEnergyStored() {
                return (int) Math.min(Integer.MAX_VALUE, capacity);
            }

            @Override
            public int receiveEnergy(int wanted, boolean simulate) {
                int moved = (int) Math.max(0, Math.min(Math.min(wanted, maxInsert), capacity - amount));
                if (!simulate) {
                    amount += moved;
                    inserted += moved;
                }
                return moved;
            }

            @Override
            public int extractEnergy(int wanted, boolean simulate) {
                int moved = (int) Math.max(0, Math.min(Math.min(wanted, maxExtract), amount));
                if (!simulate) {
                    amount -= moved;
                    extracted += moved;
                }
                return moved;
            }

            @Override
            public boolean canExtract() {
                return maxExtract > 0;
            }

            @Override
            public boolean canReceive() {
                return maxInsert > 0;
            }
        };
    }

    /** Gives energy to something else. */
    public void push(IEnergyStorage target, long max) {
        int wanted = (int) Math.min(Math.min(max, amount), Integer.MAX_VALUE);
        if (wanted > 0 && target.canReceive()) {
            access(0, wanted).extractEnergy(target.receiveEnergy(wanted, false), false);
        }
    }
}
