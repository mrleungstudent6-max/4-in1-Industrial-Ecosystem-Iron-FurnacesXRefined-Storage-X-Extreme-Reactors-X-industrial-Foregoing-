package industrialnexus.extremereactors.machine;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.resource.Resource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/** Lets the outside only put things in, or only take things out. */
public record PortAccess<R extends Resource>(ResourceHandler<R> inner, boolean canInsert, boolean canExtract) implements ResourceHandler<R> {
    @Override
    public int size() {
        return inner.size();
    }

    @Override
    public R getResource(int index) {
        return inner.getResource(index);
    }

    @Override
    public long getAmountAsLong(int index) {
        return inner.getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, R resource) {
        return inner.getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, R resource) {
        return canInsert && inner.isValid(index, resource);
    }

    @Override
    public int insert(int index, R resource, int amount, TransactionContext transaction) {
        return canInsert ? inner.insert(index, resource, amount, transaction) : 0;
    }

    @Override
    public int extract(int index, R resource, int amount, TransactionContext transaction) {
        return canExtract ? inner.extract(index, resource, amount, transaction) : 0;
    }
}
