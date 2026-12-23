/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.datagenerator.loot;

import com.hrznstudio.titanium.datagenerator.loot.block.BasicBlockLootTables;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Loot tables of blocks. Since Minecraft 26.4 these are entries of a registry and not a data provider of their own: add this to
 * the registry of loot tables, for example with {@code event.subpack("", gatherer -> gatherer.add(Registries.LOOT_TABLE, provider))}.
 */
public class TitaniumLootTableProvider extends LootTableProvider {
    private final Supplier<List<Block>> blocksToProcess;

    public TitaniumLootTableProvider(Supplier<List<Block>> blocks) {
        this(blocks, new ArrayList<>());
    }

    private TitaniumLootTableProvider(Supplier<List<Block>> blocks, List<SubProviderEntry> tables) {
        super(Set.of(), tables);
        this.blocksToProcess = blocks;
        tables.add(new SubProviderEntry(this::createBlockLootTables, LootContextParamSets.BLOCK));
    }

    protected BasicBlockLootTables createBlockLootTables(LootTableSubProvider.Context context) {
        return new BasicBlockLootTables(blocksToProcess, context);
    }
}
