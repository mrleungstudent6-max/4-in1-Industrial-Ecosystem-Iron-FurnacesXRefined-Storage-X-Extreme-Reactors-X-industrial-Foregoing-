package industrialnexus.neo.neoforge.common.loot;

import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.item.ItemInstance;

public final class NeoForgeLootContextParams {
    /** The stack that is asked about, such as the fuel of a furnace. */
    public static final ContextKey<ItemInstance> QUERIED_STACK = new ContextKey<>(Identifier.fromNamespaceAndPath("neoforge", "queried_stack"));

    private NeoForgeLootContextParams() {}
}
