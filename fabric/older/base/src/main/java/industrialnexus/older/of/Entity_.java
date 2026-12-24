package industrialnexus.older.of;

import industrialnexus.older.DamageSources;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class Entity_ {
    private Entity_() {}

    public static Level level(Entity entity) { return entity.level; }

    public static boolean onGround(Entity entity) { return entity.isOnGround(); }

    public static DamageSources damageSources(Entity entity) { return DamageSources.INSTANCE; }

    public static boolean dismountsUnderwater(Entity entity) { return !entity.rideableUnderWater(); }

    public static Packet impl_getAddEntityPacket(Entity entity) { return new ClientboundAddEntityPacket(entity); }
}
