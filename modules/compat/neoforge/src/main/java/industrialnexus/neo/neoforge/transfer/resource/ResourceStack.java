/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.4.1.5-beta for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.transfer.resource;

import industrialnexus.neo.neoforge.transfer.ResourceHandlerUtil;

/**
 * Creates a resource stack from a given {@link Resource resource} and {@code amount}.
 *
 * @param resource The resource to wrap the stack around.
 * @param amount   The amount of the resource the stack is holding.
 */
public record ResourceStack<T extends Resource>(T resource, int amount) {
    /**
     * Checks if the resource stack is empty, meaning that the amount is zero
     * or that the resource is {@link Resource#isEmpty() empty}.
     *
     * @return {@code true} if empty
     */
    public boolean isEmpty() {
        return ResourceHandlerUtil.isEmpty(resource(), amount());
    }

    @Override
    public String toString() {
        return amount + "x " + resource;
    }
}
