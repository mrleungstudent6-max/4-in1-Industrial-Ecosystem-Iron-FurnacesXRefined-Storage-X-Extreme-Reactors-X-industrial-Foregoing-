package industrialnexus.back.of;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;

public final class AbstractArrow_ {
    private AbstractArrow_() {}

    public static ItemStack getWeaponItem(AbstractArrow arrow) { return arrow instanceof ArrowItem a ? a.nexus$weapon() : ItemStack.EMPTY; }

    /** The item that an arrow of a module is made from. */
    public interface ArrowItem { ItemStack nexus$weapon(); }
}
