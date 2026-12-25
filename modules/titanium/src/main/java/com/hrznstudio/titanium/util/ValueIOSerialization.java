/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import industrialnexus.storage.TagValueInput;
import industrialnexus.storage.TagValueOutput;
import industrialnexus.storage.ValueIOSerializable;

public final class ValueIOSerialization {
    private ValueIOSerialization() {
    }

    public static CompoundTag save(HolderLookup.Provider provider, ValueIOSerializable serializable) {
        TagValueOutput output = TagValueOutput.create(provider);
        serializable.serialize(output);
        return output.buildResult();
    }

    public static void load(HolderLookup.Provider provider, CompoundTag tag, ValueIOSerializable serializable) {
        serializable.deserialize(TagValueInput.create(provider, tag));
    }
}
