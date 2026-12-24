package industrialnexus.neo.fml.event.lifecycle;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** Everything runs on one thread here, so queued work is done at once. */
public class ParallelDispatchEvent extends Event implements IModBusEvent {
    public CompletableFuture<Void> enqueueWork(Runnable work) {
        work.run();
        return CompletableFuture.completedFuture(null);
    }

    public <T> CompletableFuture<T> enqueueWork(Supplier<T> work) { return CompletableFuture.completedFuture(work.get()); }
}
