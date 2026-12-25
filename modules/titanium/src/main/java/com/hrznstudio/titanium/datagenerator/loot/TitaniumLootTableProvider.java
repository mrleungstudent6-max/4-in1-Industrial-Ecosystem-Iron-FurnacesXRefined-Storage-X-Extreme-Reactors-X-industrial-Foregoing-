/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): ported to Minecraft 26.3.
package com.hrznstudio.titanium.datagenerator.loot;

import net.minecraft.data.loot.LootTableSubProvider;
import java.util.Set;
import com.hrznstudio.titanium.datagenerator.loot.block.BasicBlockLootTables;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.WritableRegistry;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContextSource;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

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
