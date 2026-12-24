package industrialnexus.oldest.of;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;

public final class MultiPlayerGameMode_ {
    private MultiPlayerGameMode_() {}

    public static InteractionResult useItem(MultiPlayerGameMode mode, Player player, InteractionHand hand) { return mode.useItem(player, player.level, hand); }

    public static InteractionResult useItemOn(MultiPlayerGameMode mode, LocalPlayer player, InteractionHand hand, BlockHitResult hit) { return mode.useItemOn(player, (ClientLevel) player.level, hand, hit); }
}
