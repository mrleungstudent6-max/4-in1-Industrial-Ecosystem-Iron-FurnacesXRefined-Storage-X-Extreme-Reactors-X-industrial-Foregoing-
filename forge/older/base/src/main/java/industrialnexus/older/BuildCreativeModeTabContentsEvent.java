package industrialnexus.older;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.event.IModBusEvent;

/** Newer versions of Forge ask with such an event what else is in a tab. */
public class BuildCreativeModeTabContentsEvent extends Event implements IModBusEvent, CreativeModeTab$Output {
    private final ResourceKey<CreativeModeTab> key;
    private final FabricItemGroupEntries entries;

    /** Events need one without parameters. */
    public BuildCreativeModeTabContentsEvent() { this(null, null); }

    BuildCreativeModeTabContentsEvent(ResourceKey<CreativeModeTab> key, FabricItemGroupEntries entries) {
        this.key = key;
        this.entries = entries;
    }

    public ResourceKey<CreativeModeTab> getTabKey() { return key; }

    public CreativeModeTab$ItemDisplayParameters getParameters() { return entries.getContext(); }

    @Override
    public void accept(ItemStack stack, CreativeModeTab$TabVisibility where) { entries.accept(stack, where); }
}
