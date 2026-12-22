package industrialnexus.neo.neoforge.common;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Collection;

public final class CommonHooks {
    private CommonHooks() {}

    public static InteractionResult onPlaceItemIntoWorld(UseOnContext context) { return context.getItemInHand().useOn(context); }

    /** There is no such event on other loaders, so no mod changes the drops. */
    public static boolean onLivingDrops(LivingEntity entity, DamageSource source, Collection<ItemEntity> drops, boolean recentlyHit) { return false; }
}
