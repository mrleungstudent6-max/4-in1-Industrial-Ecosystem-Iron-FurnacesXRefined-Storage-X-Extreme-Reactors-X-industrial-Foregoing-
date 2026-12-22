package industrialnexus.extremereactors.client;

import industrialnexus.extremereactors.GameData;
import industrialnexus.extremereactors.Reactant;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/** Tells in advanced tooltips (F3 + H) what can be used inside the machines. */
final class Tooltips {
    private Tooltips() {
    }

    static void add(ItemTooltipEvent event) {
        if (!event.getFlags().isAdvanced()) {
            return;
        }
        Item item = event.getItemStack().getItem();
        BlockState state = null;
        boolean fuel = Reactant.of(item, true) != null;
        if (item instanceof BlockItem block) {
            state = block.getBlock().defaultBlockState();
        } else if (item instanceof BucketItem bucket) {
            state = bucket.getContent().defaultFluidState().createLegacyBlock();
            fuel |= Reactant.of(bucket.getContent(), true) != null;
        }
        if (fuel) {
            line(event, "reactant.fuel");
        }
        if (state != null && !state.isAir()) {
            if (GameData.moderator(state) != null) {
                line(event, "moderator");
            }
            if (GameData.coil(state) != null) {
                line(event, "coil");
            }
        }
    }

    private static void line(ItemTooltipEvent event, String what) {
        event.getToolTip().add(Component.translatable("api.bigreactors.reactor.tooltip." + what).withStyle(ChatFormatting.DARK_GREEN));
    }
}
