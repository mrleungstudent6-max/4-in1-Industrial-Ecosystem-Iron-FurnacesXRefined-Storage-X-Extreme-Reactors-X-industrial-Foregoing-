package industrialnexus.neo.neoforge.transfer.transaction;

/** The transaction of another transfer system that opens and closes together with one of ours. */
public interface TransactionTwin {
    void close(boolean aborted);

    /** @return true if the work after a root commit was taken over, because the other system is still closing */
    default boolean delayRootCommit(Runnable work) { return false; }
}
