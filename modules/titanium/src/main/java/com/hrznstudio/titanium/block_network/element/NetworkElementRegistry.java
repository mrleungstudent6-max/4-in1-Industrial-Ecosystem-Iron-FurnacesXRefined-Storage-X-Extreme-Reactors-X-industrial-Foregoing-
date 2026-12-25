/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.hrznstudio.titanium.block_network.element;

import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public class NetworkElementRegistry {

    public static final NetworkElementRegistry INSTANCE = new NetworkElementRegistry();

    private final Map<ResourceLocation, NetworkElementFactory> factories = new HashMap<>();

    private NetworkElementRegistry() {
    }

    public void addFactory(ResourceLocation id, NetworkElementFactory factory) {
        if (factories.containsKey(id)) {
            throw new RuntimeException("Cannot register duplicate pipe factory " + id.toString());
        }

        factories.put(id, factory);
    }

    @Nullable
    public NetworkElementFactory getFactory(ResourceLocation id) {
        return factories.get(id);
    }

}
