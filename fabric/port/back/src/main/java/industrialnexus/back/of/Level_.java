package industrialnexus.back.of;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

public final class Level_ {
    private Level_() {}

    public static void playSound(Level level, @Nullable Player player, double x, double y, double z, Holder sound, SoundSource source, float volume, float pitch) { level.playSound(player, x, y, z, (SoundEvent) sound.value(), source, volume, pitch); }

    /** Everything about it is static here. */
    public static @Nullable PotionBrewing potionBrewing(Level level) { return null; }

    public static void gameEvent(Level level, Holder event, BlockPos pos, GameEvent.Context context) { level.gameEvent((GameEvent) event.value(), pos, context); }
}
