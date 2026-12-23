package industrialnexus.back.of;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.gameevent.GameEvent;

public final class GameEvent_ {
    public static final Holder.Reference BLOCK_CHANGE = GameEvent.BLOCK_CHANGE.builtInRegistryHolder();
    public static final Holder.Reference BLOCK_PLACE = GameEvent.BLOCK_PLACE.builtInRegistryHolder();
    public static final Holder.Reference FLUID_PICKUP = GameEvent.FLUID_PICKUP.builtInRegistryHolder();
    public static final Holder.Reference FLUID_PLACE = GameEvent.FLUID_PLACE.builtInRegistryHolder();

    private GameEvent_() {}
}
