/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): without what only NeoForge has.
package com.hrznstudio.titanium.datagenerator.loot;

import com.hrznstudio.titanium.datagenerator.loot.block.BasicBlockLootTables;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.WritableRegistry;
import net.minecraft.data.PackOutput;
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

    public TitaniumLootTableProvider(PackOutput output, Supplier<List<Block>> blocks, CompletableFuture<HolderLookup.Provider> providerCompletableFuture) {
        this(output, blocks, new ArrayList<>(), providerCompletableFuture);
    }

    private TitaniumLootTableProvider(PackOutput output, Supplier<List<Block>> blocks, List<SubProviderEntry> tables, CompletableFuture<HolderLookup.Provider> providerCompletableFuture) {
        super(output, new HashSet<>(), tables, providerCompletableFuture);
        this.blocksToProcess = blocks;
        tables.add(new SubProviderEntry(this::createBlockLootTables, LootContextParamSets.BLOCK));
    }

    protected BasicBlockLootTables createBlockLootTables(HolderLookup.Provider prov) {
        return new BasicBlockLootTables(blocksToProcess, prov);
    }
}
