package industrialnexus.neo.neoforge.capabilities;

import industrialnexus.neo.fml.ModLoader;
import industrialnexus.neo.neoforge.fluids.capability.wrappers.FluidBucketWrapper;
import industrialnexus.neo.neoforge.items.wrapper.InvWrapper;
import industrialnexus.neo.neoforge.items.wrapper.PlayerInvWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;

public final class CapabilityHooks {
    static boolean initFinished;
    private CapabilityHooks() {}

    public static void init() {
        var event = new RegisterCapabilitiesEvent();
        for (Item item : BuiltInRegistries.ITEM) if (item == Items.MILK_BUCKET || item.getClass() == BucketItem.class) event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> new FluidBucketWrapper(stack), item);
        ModLoader.post(event);
        for (var type : java.util.List.of(EntityType.CHEST_BOAT, EntityType.CHEST_MINECART, EntityType.HOPPER_MINECART)) {
            event.registerEntity(Capabilities.ItemHandler.ENTITY, type, (entity, context) -> new InvWrapper((net.minecraft.world.Container) entity));
            event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, type, (entity, context) -> new InvWrapper((net.minecraft.world.Container) entity));
        }
        event.registerEntity(Capabilities.ItemHandler.ENTITY, EntityType.PLAYER, (player, context) -> new PlayerInvWrapper(player.getInventory()));
        initFinished = true;
    }

    /** The holders of what a level must tell when an ability changes. */
    public interface Listening {
        CapabilityListenerHolder nexus$listeners();
    }

    public static void invalidate(Level level, BlockPos pos) { if (level instanceof Listening l) l.nexus$listeners().invalidatePos(pos); }
    public static void invalidate(Level level, ChunkAccess chunk) { if (level instanceof Listening l) l.nexus$listeners().invalidateChunk(chunk.getPos()); }
}
