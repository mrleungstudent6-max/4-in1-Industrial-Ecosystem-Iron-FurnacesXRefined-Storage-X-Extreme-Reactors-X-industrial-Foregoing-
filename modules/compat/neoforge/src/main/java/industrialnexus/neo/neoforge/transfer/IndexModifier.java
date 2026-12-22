/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.4.1.5-beta for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.transfer;

import industrialnexus.neo.neoforge.transfer.resource.Resource;

/**
 * Represents a function to directly mutate the resource and amount at a specific index of a {@link ResourceHandler}.
 */
@FunctionalInterface
public interface IndexModifier<T extends Resource> {
    /**
     * Overrides the resource and amount at the given index.
     *
     * @param index    The index to set the resource at.
     * @param resource The resource to set.
     * @param amount   The amount of the resource to set.
     */
    void set(int index, T resource, int amount);
}
