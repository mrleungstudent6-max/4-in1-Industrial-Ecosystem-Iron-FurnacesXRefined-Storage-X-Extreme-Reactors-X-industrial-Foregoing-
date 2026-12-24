package industrialnexus.oldest.of;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;

/** Boats carry no chests yet, so nothing is found in them. */
public final class EntityType_ {
    private EntityType_() {}

    public static final EntityType<Boat> CHEST_BOAT = EntityType.BOAT;
}
