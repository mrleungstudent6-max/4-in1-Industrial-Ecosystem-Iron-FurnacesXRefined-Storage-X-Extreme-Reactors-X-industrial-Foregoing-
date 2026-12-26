package industrialnexus.extremereactors.block;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Switches ports (see {@link DeviceBlock}) and, while sneaking, takes a part out. The game never asks the block when a sneaking
 * player holds something, so that second use has to be here.
 */
public class WrenchItem extends Item {
    public WrenchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        BlockState state = context.getLevel().getBlockState(context.getClickedPos());
        if (player == null || !player.isSecondaryUseActive() || !(state.getBlock() instanceof DeviceBlock)) {
            return super.useOn(context);
        }
        if (context.getLevel() instanceof ServerLevel level) {
            DeviceBlock.takeOut(state, level, context.getClickedPos(), player, context.getItemInHand());
        }
        return InteractionResult.SUCCESS;
    }
}
