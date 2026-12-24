package industrialnexus.older.of;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.sounds.SoundEvents;

public final class SoundEvents_ {
    public static final Holder.Reference UI_BUTTON_CLICK = (Holder.Reference) Registry.SOUND_EVENT.getHolderOrThrow(Registry.SOUND_EVENT.getResourceKey(SoundEvents.UI_BUTTON_CLICK).orElseThrow());

    private SoundEvents_() {}
}
