package industrialnexus.oldest.of;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;

public final class LootTable_ {
    private LootTable_() {}

    public static ObjectArrayList getRandomItems(LootTable table, LootContext context) { return new ObjectArrayList<>(table.getRandomItems(context)); }
}
