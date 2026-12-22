package industrialnexus.neo.forge;

import industrialnexus.neo.neoforge.common.NeoForgeMod;
import industrialnexus.neo.neoforge.transfer.ResourceHandler;
import industrialnexus.neo.neoforge.transfer.access.ItemAccess;
import industrialnexus.neo.neoforge.transfer.fluid.FluidResource;
import industrialnexus.neo.neoforge.transfer.item.ItemResource;
import industrialnexus.neo.neoforge.transfer.transaction.TransactionContext;
import net.minecraft.world.item.Items;

/** Vanilla's milk is not a fluid, and Forge only knows its bucket when a mod asks for that. */
record MilkBucket(ItemAccess access) implements ResourceHandler<FluidResource> {
    private boolean isFull() { return access.getAmount() > 0 && access.getResource().is(Items.MILK_BUCKET); }

    @Override
    public int size() { return 1; }

    @Override
    public FluidResource getResource(int index) { return isFull() ? FluidResource.of(NeoForgeMod.MILK.get()) : FluidResource.EMPTY; }

    @Override
    public long getAmountAsLong(int index) { return isFull() ? 1000 : 0; }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) { return 1000; }

    @Override
    public boolean isValid(int index, FluidResource resource) { return resource.is(NeoForgeMod.MILK.get()); }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) { return 0; }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return amount >= 1000 && isFull() && resource.equals(getResource(0)) && access.exchange(ItemResource.of(Items.BUCKET), 1, transaction) == 1 ? 1000 : 0;
    }
}
