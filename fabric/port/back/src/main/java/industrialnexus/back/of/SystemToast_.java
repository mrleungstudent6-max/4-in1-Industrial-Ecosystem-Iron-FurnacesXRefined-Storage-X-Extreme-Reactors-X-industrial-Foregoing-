package industrialnexus.back.of;

import industrialnexus.back.SystemToast$SystemToastId;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

public final class SystemToast_ {
    private SystemToast_() {}

    public static SystemToast multiline(Minecraft client, SystemToast$SystemToastId id, Component title, Component text) { return SystemToast.multiline(client, SystemToast.SystemToastIds.PERIODIC_NOTIFICATION, title, text); }
}
