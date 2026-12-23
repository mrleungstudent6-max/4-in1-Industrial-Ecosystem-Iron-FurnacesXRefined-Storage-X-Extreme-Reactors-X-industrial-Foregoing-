// Copied from NeoForge 21.1.268 for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package industrialnexus.neo.neoforge.registries.callback;


/**
 * Marker interface for registry callbacks.
 * Register to {@link IRegistryExtension#addCallback(RegistryCallback)}.
 */
public sealed interface RegistryCallback<T> permits AddCallback, BakeCallback, ClearCallback {}
