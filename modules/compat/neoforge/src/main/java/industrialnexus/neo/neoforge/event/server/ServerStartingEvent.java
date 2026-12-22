/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.4.1.5-beta for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.event.server;

import net.minecraft.server.MinecraftServer;
import industrialnexus.neo.neoforge.event.RegisterCommandsEvent;

/**
 * Called after {@link ServerAboutToStartEvent} and before {@link ServerStartedEvent}.
 * This event allows for customizations of the server.
 *
 * If you need to add commands use {@link RegisterCommandsEvent}.
 *
 * @author cpw
 */
public class ServerStartingEvent extends ServerLifecycleEvent {
    public ServerStartingEvent(final MinecraftServer server) {
        super(server);
    }
}
