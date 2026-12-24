package industrialnexus.older;

import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.impl.item.group.ItemGroupExtensions;
import net.minecraft.core.WritableRegistry;
import net.minecraft.world.item.CreativeModeTab;

/** Fabric's way to have more tabs than the game. */
@SuppressWarnings("UnstableApiUsage")
final class TabIndex {
    private TabIndex() {}

    static int next() {
        ((ItemGroupExtensions) CreativeModeTab.TAB_BUILDING_BLOCKS).fabric_expandArray();
        return CreativeModeTab.TABS.length - 1;
    }

    static void register(WritableRegistry<CreativeModeTab> registry) { FabricRegistryBuilder.from(registry).buildAndRegister(); }
}
