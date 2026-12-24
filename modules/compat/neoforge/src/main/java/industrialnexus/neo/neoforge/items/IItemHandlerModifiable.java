// Copied from NeoForge 26.1.2.126 for Industrial Nexus (2026-12); the package was renamed so that it cannot clash with NeoForge.
/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package industrialnexus.neo.neoforge.items;

import net.minecraft.world.item.ItemStack;
import industrialnexus.neo.neoforge.transfer.IndexModifier;
import industrialnexus.neo.neoforge.transfer.item.ResourceHandlerSlot;

/**
 * @deprecated Replaced by the {@link IndexModifier} interface for usage in {@link ResourceHandlerSlot}.
 */
@Deprecated(since = "1.21.9", forRemoval = true)
public interface IItemHandlerModifiable extends IItemHandler {
    /**
     * Overrides the stack in the given slot. This method is used by the
     * standard Forge helper methods and classes. It is not intended for
     * general use by other mods, and the handler may throw an error if it
     * is called unexpectedly.
     *
     * @param slot  Slot to modify
     * @param stack ItemStack to set slot to (may be empty).
     * @throws RuntimeException if the handler is called in a way that the handler
     *                          was not expecting.
     **/
    void setStackInSlot(int slot, ItemStack stack);
}
