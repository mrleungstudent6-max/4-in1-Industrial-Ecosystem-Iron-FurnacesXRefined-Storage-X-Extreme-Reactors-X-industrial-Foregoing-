package industrialnexus.older.mixin;

import industrialnexus.older.Tabs;
import java.util.List;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The search asks every item for what it shows. */
@Mixin(Item.class)
public abstract class ItemMixin {
    @Inject(method = "fillItemCategory", at = @At("HEAD"), cancellable = true)
    private void nexus$search(CreativeModeTab tab, NonNullList<ItemStack> into, CallbackInfo info) {
        if (tab != CreativeModeTab.TAB_SEARCH) return;
        List<ItemStack> ours = Tabs.search((Item) (Object) this);
        if (ours == null) return;
        into.addAll(ours);
        info.cancel();
    }
}
