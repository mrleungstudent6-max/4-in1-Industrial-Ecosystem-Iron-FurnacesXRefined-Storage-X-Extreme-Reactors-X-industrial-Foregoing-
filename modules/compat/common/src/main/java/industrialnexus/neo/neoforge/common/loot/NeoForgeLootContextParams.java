package industrialnexus.neo.neoforge.common.loot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemStack;

public final class NeoForgeLootContextParams {
    /** The stack that is asked about, such as the fuel of a furnace. */
    public static final ContextKey<ItemStack> QUERIED_STACK = new ContextKey<>(ResourceLocation.fromNamespaceAndPath("neoforge", "queried_stack"));

    private NeoForgeLootContextParams() {}
}
