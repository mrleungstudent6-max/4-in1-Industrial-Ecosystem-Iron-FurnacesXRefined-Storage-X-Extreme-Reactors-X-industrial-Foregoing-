/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.4.1.5-beta for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.client.event;

import industrialnexus.neo.bus.api.Event;

/**
 * Base class of the two client tick events.
 * <p>
 * For the event that fires once per frame (instead of per tick), see {@link RenderFrameEvent}.
 * <p>
 * Note that tick events will only start being emitted once the first {@link ClientResourceLoadFinishedEvent resource reload has completed}.
 * 
 * @see ClientTickEvent.Pre
 * @see ClientTickEvent.Post
 */
public abstract class ClientTickEvent extends Event {
    /**
     * {@link ClientTickEvent.Pre} is fired once per client tick, before the client performs work for the current tick.
     * <p>
     * This event only fires on the physical client.
     */
    public static class Pre extends ClientTickEvent {
        public Pre() {}
    }

    /**
     * {@link ClientTickEvent.Post} is fired once per client tick, after the client performs work for the current tick.
     * <p>
     * This event only fires on the physical client.
     */
    public static class Post extends ClientTickEvent {
        public Post() {}
    }
}
