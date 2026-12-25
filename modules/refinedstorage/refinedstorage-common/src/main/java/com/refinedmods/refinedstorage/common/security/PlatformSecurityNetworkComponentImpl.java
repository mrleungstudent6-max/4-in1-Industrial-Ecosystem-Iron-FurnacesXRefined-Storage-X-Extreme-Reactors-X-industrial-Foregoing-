// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.4.
package com.refinedmods.refinedstorage.common.security;

import com.refinedmods.refinedstorage.api.network.impl.security.SecurityNetworkComponentImpl;
import com.refinedmods.refinedstorage.api.network.security.Permission;
import com.refinedmods.refinedstorage.api.network.security.SecurityPolicy;
import com.refinedmods.refinedstorage.common.api.security.PlatformSecurityNetworkComponent;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.mojang.authlib.GameProfile;

public class PlatformSecurityNetworkComponentImpl extends SecurityNetworkComponentImpl
    implements PlatformSecurityNetworkComponent {
    public PlatformSecurityNetworkComponentImpl(final SecurityPolicy defaultPolicy) {
        super(defaultPolicy);
    }

    @Override
    public boolean isAllowed(final Permission permission, final ServerPlayer player) {
        final ServerLevel level = player.serverLevel();
        final MinecraftServer server = level.getServer();
        final GameProfile profile = player.getGameProfile();
        if (server.getPlayerList().isOp(profile)) {
            return true;
        }
        final PlayerSecurityActor actor = new PlayerSecurityActor(profile.getId());
        return super.isAllowed(permission, actor);
    }
}
