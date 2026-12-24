package industrialnexus.older.of;

import industrialnexus.older.AttachmentAccess;
import industrialnexus.older.AttachmentType;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public final class Player_ {
    private Player_() {}

    @SuppressWarnings("unchecked")
    public static @Nullable Object setAttached(Player player, AttachmentType type, @Nullable Object value) { return AttachmentAccess.set(type, player, value); }

    public static @Nullable Object getAttached(Player player, AttachmentType type) { return AttachmentAccess.get(type, player); }
}
