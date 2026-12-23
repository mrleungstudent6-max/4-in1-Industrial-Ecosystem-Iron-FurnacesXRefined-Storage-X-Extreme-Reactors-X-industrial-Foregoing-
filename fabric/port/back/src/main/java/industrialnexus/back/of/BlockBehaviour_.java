package industrialnexus.back.of;

import industrialnexus.back.ItemInteractionResult;
import industrialnexus.back.UseBack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class BlockBehaviour_ {
    private BlockBehaviour_() {}

    public static InteractionResult over_use__useWithoutItem(BlockBehaviour block, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        UseBack use = (UseBack) block;
        ItemInteractionResult first = use.useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (first != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION || hand != InteractionHand.MAIN_HAND) return first.result();
        return use.useWithoutItem(state, level, pos, player, hit);
    }

    public static InteractionResult over_use__useItemOn(BlockBehaviour block, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) { return over_use__useWithoutItem(block, state, level, pos, player, hand, hit); }

    public static ItemInteractionResult super_useItemOn(BlockBehaviour block, ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) { return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
}
