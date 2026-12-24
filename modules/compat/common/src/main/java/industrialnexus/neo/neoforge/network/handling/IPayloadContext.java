package industrialnexus.neo.neoforge.network.handling;

import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

import java.util.concurrent.CompletableFuture;

/** Handlers always run on the main thread of their side. */
public interface IPayloadContext {
    Player player();

    PacketFlow flow();

    void reply(CustomPacketPayload payload);

    default CompletableFuture<Void> enqueueWork(Runnable task) {
        task.run();
        return CompletableFuture.completedFuture(null);
    }
}
