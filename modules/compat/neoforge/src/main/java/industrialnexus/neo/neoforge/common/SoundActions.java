/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

// Copied from NeoForge 26.1.2.126 for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
package industrialnexus.neo.neoforge.common;

/**
 * A utility holding common sound actions.
 */
public final class SoundActions {
    private SoundActions() {
        throw new AssertionError("SoundActions should not be instantiated.");
    }

    /**
     * When a bucket is being filled by a fluid.
     */
    public static final SoundAction BUCKET_FILL = SoundAction.get("bucket_fill");

    /**
     * When a bucket is emptying a fluid.
     */
    public static final SoundAction BUCKET_EMPTY = SoundAction.get("bucket_empty");

    /**
     * When the fluid is being vaporized.
     */
    public static final SoundAction FLUID_VAPORIZE = SoundAction.get("fluid_vaporize");

    /**
     * When a Pointed Dripstone drips this fluid into an empty cauldron.
     */
    public static final SoundAction CAULDRON_DRIP = SoundAction.get("cauldron_drip");
}
