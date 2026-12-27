// Written for Industrial Nexus (2026-12).
package ironfurnaces.container.slots;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.EventHooks;

import java.lang.reflect.Method;
import java.util.Arrays;

/** Tells other mods that a player took a smelted item. The event has the amount in NeoForge for Minecraft 1.21.3, but not in that for 1.21.2. */
final class SmeltedEvent {
    private static final Method FIRE = Arrays.stream(EventHooks.class.getMethods()).filter(method -> method.getName().equals("firePlayerSmeltedEvent")).findFirst().orElseThrow();

    private SmeltedEvent() {}

    static void fire(Player player, ItemStack stack, int amount) {
        try {
            if (FIRE.getParameterCount() == 3) FIRE.invoke(null, player, stack, amount);
            else FIRE.invoke(null, player, stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
