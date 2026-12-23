package industrialnexus.back;

import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public record ServerPlayNetworking$Context(MinecraftServer server, ServerPlayer player, PacketSender responseSender) {}
