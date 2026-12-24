package industrialnexus.older;

import net.minecraftforge.fml.InterModComms;
import net.minecraftforge.fml.event.lifecycle.InterModEnqueueEvent;
import top.theillusivec4.curios.api.SlotTypeMessage;
import top.theillusivec4.curios.api.SlotTypePreset;

/** On 1.19.2 a mod asks Curios for its slots with a message, later versions read them from a data pack. Only loaded when Curios is there. */
final class CuriosSlots {
    private CuriosSlots() {}

    static void ask(InterModEnqueueEvent event) {
        for (SlotTypePreset slot : new SlotTypePreset[] {SlotTypePreset.BACK, SlotTypePreset.HEAD})
            InterModComms.sendTo("industrialforegoing", "curios", SlotTypeMessage.REGISTER_TYPE, () -> slot.getMessageBuilder().size(1).cosmetic().build());
    }
}
