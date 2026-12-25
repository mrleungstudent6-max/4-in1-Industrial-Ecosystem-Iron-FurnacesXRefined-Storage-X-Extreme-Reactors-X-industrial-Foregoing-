/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.4.
package com.hrznstudio.titanium.reward.storage;

import industrialnexus.storage.Nbt;
import com.hrznstudio.titanium.nbthandler.INBTSerializable;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;

public class EnabledRewards implements INBTSerializable<CompoundTag> {

    private HashMap<ResourceLocation, String> enabled;

    public EnabledRewards() {
        this.enabled = new HashMap<>();
    }

    public HashMap<ResourceLocation, String> getEnabled() {
        return enabled;
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag compoundNBT = new CompoundTag();
        enabled.forEach((resourceLocation, s) -> compoundNBT.putString(resourceLocation.toString(), s));
        return compoundNBT;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        enabled.clear();
        Nbt.keySet(nbt).forEach(s -> enabled.put(ResourceLocation.parse(s), Nbt.getStringOr(nbt, s, "")));
    }
}
