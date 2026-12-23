/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.datagenerator.model;

import com.google.gson.JsonObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nonnull;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

public class BlockItemModelGeneratorProvider implements DataProvider {

    private final Path folder;
    private final String modid;
    private final Supplier<List<Block>> blocksToProcess;

    public BlockItemModelGeneratorProvider(DataGenerator generator, String modid, Supplier<List<Block>> blocksToProcess) {
        this(generator.getOutputFolder(), modid, blocksToProcess);
    }

    public BlockItemModelGeneratorProvider(PackOutput output, String modid, Supplier<List<Block>> blocksToProcess) {
        this(output.getOutputFolder(), modid, blocksToProcess);
    }

    private BlockItemModelGeneratorProvider(Path folder, String modid, Supplier<List<Block>> blocksToProcess) {
        this.folder = folder;
        this.modid = modid;
        this.blocksToProcess = blocksToProcess;
    }

    private static JsonObject createModel(Block block) {
        JsonObject object = new JsonObject();
        Identifier blockRL = BuiltInRegistries.BLOCK.getKey(block);
        object.addProperty("parent", blockRL.getNamespace() + ":block/" + blockRL.getPath());
        return object;
    }

    @Override
    public CompletableFuture<?> run(@Nonnull CachedOutput cache) {
        Path output = folder.resolve("assets/" + modid + "/models/item/");
        // Written through the cache: the game removes files that the cache does not know when it has finished.
        return CompletableFuture.allOf(blocksToProcess.get().stream()
            .map(block -> DataProvider.saveStable(cache, createModel(block), output.resolve(BuiltInRegistries.BLOCK.getKey(block).getPath() + ".json")))
            .toArray(CompletableFuture[]::new));
    }

    @Override
    @Nonnull
    public String getName() {
        return "Block Model Item Generator (" + modid + ")";
    }
}
