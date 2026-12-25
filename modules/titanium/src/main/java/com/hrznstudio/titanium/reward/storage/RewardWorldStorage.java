/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.hrznstudio.titanium.reward.storage;

import industrialnexus.storage.Nbt;
import com.hrznstudio.titanium.reward.RewardManager;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import industrialnexus.storage.SavedDataType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class RewardWorldStorage extends SavedData {
    public static String NAME = "TitaniumReward";
    public static final SavedDataType<RewardWorldStorage> TYPE = new SavedDataType<>(
        NAME,
        level -> new RewardWorldStorage(),
        level -> CompoundTag.CODEC.xmap(
            tag -> new RewardWorldStorage().load(tag, level.registryAccess()),
            data -> data.save(new CompoundTag(), level.registryAccess())));
    private HashMap<UUID, EnabledRewards> rewards;
    private List<ResourceLocation> freeRewards;
    private List<UUID> configuredPlayers;

    private RewardWorldStorage() {
        this.rewards = new HashMap<>();
        this.freeRewards = new ArrayList<>();
        this.configuredPlayers = new ArrayList<>();
    }

    public static RewardWorldStorage get(ServerLevel world) {
        return TYPE.computeIfAbsent(world);
    }

    public void remove(UUID uuid, ResourceLocation resourceLocation) {
        rewards.computeIfAbsent(uuid, uuid1 -> new EnabledRewards()).getEnabled().remove(resourceLocation);
    }

    public void add(UUID uuid, ResourceLocation resourceLocation, String option) {
        rewards.computeIfAbsent(uuid, uuid1 -> new EnabledRewards()).getEnabled().put(resourceLocation, option);
    }

    public void addFree(ResourceLocation resourceLocation) {
        freeRewards.add(resourceLocation);
    }

    public List<ResourceLocation> getFreeRewards() {
        return freeRewards;
    }

    public List<UUID> getConfiguredPlayers() {
        return configuredPlayers;
    }


    public RewardWorldStorage load(CompoundTag nbt, HolderLookup.Provider provider) {
        CompoundTag compoundNBT = Nbt.getCompoundOrEmpty(nbt, NAME);
        rewards.clear();
        Nbt.keySet(compoundNBT).forEach(s -> {
            EnabledRewards rewards = new EnabledRewards();
            rewards.deserializeNBT(provider, Nbt.getCompoundOrEmpty(compoundNBT, s));
            this.rewards.put(UUID.fromString(s), rewards);
        });
        freeRewards.clear();
        CompoundTag free = Nbt.getCompoundOrEmpty(nbt, "FreeRewards");
        Nbt.keySet(free).forEach(s -> freeRewards.add(ResourceLocation.parse(s)));
        configuredPlayers.clear();
        CompoundTag configured = Nbt.getCompoundOrEmpty(nbt, "ConfiguredPlayers");
        Nbt.keySet(configured).forEach(s -> configuredPlayers.add(UUID.fromString(s)));
        //CLEAN
        HashMap<UUID, ResourceLocation> toRemove = new HashMap<>();
        RewardManager.get().getRewards().forEach((uuid, rewardGiver) -> {
            rewardGiver.getRewards().forEach(reward -> {
                for (UUID configuredPlayer : rewards.keySet()) {
                    if (!reward.isPlayerValid(configuredPlayer)) {
                        toRemove.put(configuredPlayer, reward.getIdentifier());
                    }
                }
            });
        });
        toRemove.forEach(this::remove);
        return this;
    }

    public CompoundTag save(CompoundTag compound, HolderLookup.Provider provider) {
        CompoundTag compoundNBT = new CompoundTag();
        rewards.forEach((uuid, enabledRewards) -> compoundNBT.put(uuid.toString(), enabledRewards.serializeNBT(provider)));
        compound.put(NAME, compoundNBT);
        CompoundTag free = new CompoundTag();
        freeRewards.forEach(resourceLocation -> free.putBoolean(resourceLocation.toString(), true));
        compound.put("FreeRewards", free);
        CompoundTag configured = new CompoundTag();
        configuredPlayers.forEach(uuid -> configured.putBoolean(uuid.toString(), true));
        compound.put("ConfiguredPlayers", configured);
        return compound;
    }

    public CompoundTag serializeSimple(HolderLookup.Provider provider) {
        CompoundTag compoundNBT = new CompoundTag();
        rewards.forEach((uuid, enabledRewards) -> compoundNBT.put(uuid.toString(), enabledRewards.serializeNBT(provider)));
        return compoundNBT;
    }
}
