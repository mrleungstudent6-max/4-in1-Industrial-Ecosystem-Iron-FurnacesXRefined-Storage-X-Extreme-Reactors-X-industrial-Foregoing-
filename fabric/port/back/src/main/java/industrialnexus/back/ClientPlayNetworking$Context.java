package industrialnexus.back;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public record ClientPlayNetworking$Context(Minecraft client, PacketSender responseSender) {
    public LocalPlayer player() { return client.player; }
}
