package industrialnexus.back;

import java.util.List;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

@FunctionalInterface
public interface ItemTooltipCallback {
    Event<ItemTooltipCallback> EVENT = make();

    void getTooltip(ItemStack stack, Item$TooltipContext context, TooltipFlag flag, List<Component> lines);

    private static Event<ItemTooltipCallback> make() {
        Event<ItemTooltipCallback> event = EventFactory.createArrayBacked(ItemTooltipCallback.class, all -> (stack, context, flag, lines) -> {
            for (ItemTooltipCallback one : all) one.getTooltip(stack, context, flag, lines);
        });
        net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback.EVENT.register((stack, flag, lines) -> event.invoker().getTooltip(stack, Item$TooltipContext.of(Minecraft.getInstance().level), flag, lines));
        return event;
    }
}
