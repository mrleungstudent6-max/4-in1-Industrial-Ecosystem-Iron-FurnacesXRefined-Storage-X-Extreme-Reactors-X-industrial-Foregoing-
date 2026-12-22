package industrialnexus.extremereactors.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public class ControllerEntity extends PartEntity {
    public ControllerEntity(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    @Override
    public boolean hasMenu() {
        return true;
    }

    @Override
    public void gui(CompoundTag tag) {
        if (machine() != null) {
            tag.putBoolean("active", machine().active());
            machine().gui(tag);
        }
    }

    @Override
    public void action(ServerPlayer player, String action, int value, String text) {
        if (machine() != null) {
            machine().action(player, action, value);
        }
    }
}
