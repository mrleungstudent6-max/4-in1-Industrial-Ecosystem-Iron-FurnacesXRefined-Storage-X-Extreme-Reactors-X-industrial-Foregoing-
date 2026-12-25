/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.hrznstudio.titanium.json;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;

public interface IJsonProvider<T> {
    T provide(ResourceLocation key, JsonObject jsonObject) throws JsonParseException;
}
