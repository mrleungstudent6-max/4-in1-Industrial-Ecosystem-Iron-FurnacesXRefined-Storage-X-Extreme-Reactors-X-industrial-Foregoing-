package industrialnexus.older;

import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class CreativeModeTab$Builder {
    private Component title = Component.empty();
    private Supplier<ItemStack> icon = () -> ItemStack.EMPTY;
    private CreativeModeTab$DisplayItemsGenerator items = (parameters, output) -> {};

    public CreativeModeTab$Builder(CreativeModeTab$Row row, int column) {}

    public CreativeModeTab$Builder title(Component title) {
        this.title = title;
        return this;
    }

    public CreativeModeTab$Builder icon(Supplier<ItemStack> icon) {
        this.icon = icon;
        return this;
    }

    public CreativeModeTab$Builder displayItems(CreativeModeTab$DisplayItemsGenerator items) {
        this.items = items;
        return this;
    }

    public CreativeModeTab build() { return new Tabs.Tab(title, icon, items); }
}
