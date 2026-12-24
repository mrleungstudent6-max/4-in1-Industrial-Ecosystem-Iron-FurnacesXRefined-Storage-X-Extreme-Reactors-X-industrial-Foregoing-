package industrialnexus.older;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class ItemGroupEvents {
    public static final Event<ItemGroupEvents$ModifyEntriesAll> MODIFY_ENTRIES_ALL = EventFactory.createArrayBacked(ItemGroupEvents$ModifyEntriesAll.class,
            all -> (tab, entries) -> { for (ItemGroupEvents$ModifyEntriesAll one : all) one.modifyEntries(tab, entries); });

    static { Tabs.MORE.add((tab, entries) -> MODIFY_ENTRIES_ALL.invoker().modifyEntries(tab, entries)); }

    private ItemGroupEvents() {}
}
