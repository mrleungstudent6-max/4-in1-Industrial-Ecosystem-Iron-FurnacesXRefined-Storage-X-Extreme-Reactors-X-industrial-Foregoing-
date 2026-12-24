package industrialnexus.neo.neoforge.event;

import industrialnexus.neo.bus.api.Event;
import industrialnexus.neo.fml.event.IModBusEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Posted for each creative tab when its content is made. */
public final class BuildCreativeModeTabContentsEvent extends Event implements IModBusEvent, CreativeModeTab.Output {
    private final ResourceKey<CreativeModeTab> key;
    private final CreativeModeTab.ItemDisplayParameters parameters;
    private final CreativeModeTab.Output output;

    public BuildCreativeModeTabContentsEvent(ResourceKey<CreativeModeTab> key, CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        this.key = key;
        this.parameters = parameters;
        this.output = output;
    }

    public ResourceKey<CreativeModeTab> getTabKey() { return key; }

    public CreativeModeTab.ItemDisplayParameters getParameters() { return parameters; }

    @Override
    public void accept(ItemStack stack, CreativeModeTab.TabVisibility visibility) { output.accept(stack, visibility); }
}
