package industrialnexus.extremereactors.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/** Why some blocks do not make a complete machine. */
public class Problem extends Exception {
    private final @Nullable BlockPos pos;
    private final Component text;

    public Problem(@Nullable BlockPos pos, String key, Object... args) {
        super(key, null, false, false);
        this.pos = pos;
        this.text = Component.translatable(key, args);
    }

    public static Component name(Block block) {
        return block.getName();
    }

    public Component message() {
        return pos == null ? text : Component.empty().append(text).append(" [" + pos.getX() + ", " + pos.getY() + ", " + pos.getZ() + "]");
    }
}
