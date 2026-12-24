package industrialnexus.older;

import net.minecraft.core.WritableRegistry;
import net.minecraft.world.item.CreativeModeTab;

/** Forge gives every new tab a place by itself. */
final class TabIndex {
    private TabIndex() {}

    static int next() { return -1; }

    static void register(WritableRegistry<CreativeModeTab> registry) {}
}
