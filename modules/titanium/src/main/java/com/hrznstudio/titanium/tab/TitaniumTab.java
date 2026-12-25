/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): ported to Minecraft 1.21.10.
package com.hrznstudio.titanium.tab;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

public class TitaniumTab {

    private final List<Item> tabList;
    private final ResourceLocation resourceLocation;

    public TitaniumTab(ResourceLocation resourceLocation) {
        this.resourceLocation = resourceLocation;
        this.tabList = new ArrayList<>();
    }

    public List<Item> getTabList() {
        return tabList;
    }

    public ResourceLocation getIdentifier() {
        return resourceLocation;
    }
}
