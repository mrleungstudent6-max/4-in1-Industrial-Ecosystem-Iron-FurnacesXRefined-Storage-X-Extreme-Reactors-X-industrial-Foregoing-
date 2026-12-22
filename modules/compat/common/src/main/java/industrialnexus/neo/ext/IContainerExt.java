package industrialnexus.neo.ext;

import industrialnexus.neo.neoforge.transfer.transaction.TransactionContext;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** Methods that NeoForge adds to containers. */
public interface IContainerExt {
    default void setItem(int slot, ItemStack stack, boolean insideTransaction) { ((Container) this).setItem(slot, stack); }

    default void onTransfer(int slot, int change, TransactionContext transaction) {}
}
