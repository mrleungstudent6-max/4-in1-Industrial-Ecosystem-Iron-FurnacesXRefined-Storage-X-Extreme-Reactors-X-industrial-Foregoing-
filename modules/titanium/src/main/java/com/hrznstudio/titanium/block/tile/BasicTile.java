/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

// Modified for Industrial Nexus (2026-12): what is in a block falls out when it is removed.
package com.hrznstudio.titanium.block.tile;

import net.minecraft.world.level.block.Blocks;
import com.hrznstudio.titanium.block.BasicBlock;
import net.minecraft.world.Containers;
import industrialnexus.storage.TagValueOutput;
import industrialnexus.storage.TagValueInput;
import com.hrznstudio.titanium.Titanium;
import com.hrznstudio.titanium.block.BasicTileBlock;
import com.hrznstudio.titanium.nbthandler.NBTManager;
import com.hrznstudio.titanium.network.messages.TileFieldNetworkMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import industrialnexus.storage.ValueInput;
import industrialnexus.storage.ValueOutput;

import javax.annotation.Nonnull;
import javax.annotation.ParametersAreNonnullByDefault;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class BasicTile<T extends BasicTile<T>> extends BlockEntity implements IScreenInfoProvider {
    private static final Map<Class<?>, Consumer<BasicTile<?>>> CLIENT_INITIALIZERS = new ConcurrentHashMap<>();

    private final BasicTileBlock<T> basicTileBlock;

    public BasicTile(BasicTileBlock<T> base, BlockEntityType<?> blockEntityType, BlockPos pos, BlockState state) {
        super(blockEntityType, pos, state);
        this.basicTileBlock = base;
    }

    @ParametersAreNonnullByDefault
    public InteractionResult onActivated(Player player, InteractionHand hand, Direction facing, double hitX, double hitY, double hitZ) {
        return InteractionResult.SUCCESS;
    }

    public void onNeighborChanged(Block blockIn, BlockPos fromPos) {

    }

    @Override
    public void setLevel(Level p_155231_) {
        super.setLevel(p_155231_);
        if (isClient()) {
            initClient();
        }
    }

    public static <T extends BasicTile<?>> void registerClientInitializer(Class<T> type, Consumer<T> initializer) {
        CLIENT_INITIALIZERS.put(type, tile -> initializer.accept(type.cast(tile)));
    }

    public void initClient() {
        Consumer<BasicTile<?>> initializer = CLIENT_INITIALIZERS.get(getClass());
        if (initializer != null) {
            initializer.accept(this);
        }
    }

    // BlockEntity.Read
    @Override
    protected final void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loadAdditional(TagValueInput.create(registries, tag));
    }

    protected void loadAdditional(ValueInput input) {
        input.read("TitaniumData", CompoundTag.CODEC)
            .ifPresent(compound -> NBTManager.getInstance().readTileEntity(this, input.lookup(), compound));
    }

    @Override
    protected final void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveAdditional(TagValueOutput.create(registries, tag));
    }

    protected void saveAdditional(ValueOutput output) {
        CompoundTag compoundTag = new CompoundTag();
        NBTManager.getInstance().writeTileEntity(this, compoundTag);
        output.store("TitaniumData", CompoundTag.CODEC, compoundTag);
    }

    public void markForUpdate() {
        this.level.sendBlockUpdated(getBlockPos(), getLevel().getBlockState(getBlockPos()), getLevel().getBlockState(getBlockPos()), 3);
        setChanged();
    }

    @Override
    @Nonnull
    public CompoundTag getUpdateTag(HolderLookup.Provider provider) {
        CompoundTag compoundTag = saveWithoutMetadata(provider);
        NBTManager.getInstance().writeTileEntity(this, compoundTag);
        return compoundTag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this, (be, reg) -> {
            CompoundTag tag = new CompoundTag();
            NBTManager.getInstance().writeTileEntity(this, tag);
            return tag;
        });
    }

    public void updateNeigh() {
        this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
        this.level.sendBlockUpdated(this.worldPosition, this.level.getBlockState(worldPosition), this.level.getBlockState(worldPosition), 3);
    }

    public void syncObject(Object object){
        if (isServer()){
            CompoundTag nbt = NBTManager.getInstance().writeTileEntityObject(this, object, new CompoundTag());
            Titanium.NETWORK.sendToNearby(this.level, this.worldPosition, 64, new TileFieldNetworkMessage(this.worldPosition, nbt));
        }
    }

    public void handleSyncObject(CompoundTag nbt){
        NBTManager.getInstance().readTileEntity(this, level.registryAccess(), nbt);
    }

    public boolean isClient() {
        return this.level.isClientSide();
    }

    public boolean isServer() {
        return !isClient();
    }

    public BasicTileBlock<T> getBasicTileBlock() {
        return basicTileBlock;
    }

    /** What is in the block falls out here: when the neighbors are told, the block entity is gone already. */
    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level != null && state.getBlock() instanceof BasicBlock block) {
            Containers.dropContents(this.level, pos, block.getDynamicDrops(state, this.level, pos, Blocks.AIR.defaultBlockState(), false));
        }
    }
}
