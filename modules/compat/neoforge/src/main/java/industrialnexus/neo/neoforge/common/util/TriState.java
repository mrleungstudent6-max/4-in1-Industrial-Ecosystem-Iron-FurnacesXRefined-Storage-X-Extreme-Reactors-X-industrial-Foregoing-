// Copied from NeoForge 21.1.268 for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package industrialnexus.neo.neoforge.common.util;

/**
 * Represents a boolean value that can be {@code true}, {@code false} or refer to a default value.
 */
public enum TriState {
    /**
     * Represents the boolean value {@code true}.
     */
    TRUE,
    /**
     * Represents a "default" value, often used as a fallback.
     */
    DEFAULT,
    /**
     * Represents the boolean value {@code false}.
     */
    FALSE;

    // Helper methods for use in patches

    public boolean isTrue() {
        return this == TRUE;
    }

    public boolean isDefault() {
        return this == DEFAULT;
    }

    public boolean isFalse() {
        return this == FALSE;
    }
}
