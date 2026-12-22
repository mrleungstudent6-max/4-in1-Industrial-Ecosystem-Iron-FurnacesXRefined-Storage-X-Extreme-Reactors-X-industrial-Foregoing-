/*
 * This file is part of Titanium
 * Copyright (C) 2026, Horizon Studio <contact@hrznstudio.com>.
 *
 * This code is licensed under GNU Lesser General Public License v3.0, the full license text can be found in LICENSE.txt
 */

package com.hrznstudio.titanium.fluid;


import net.minecraft.util.Util;
import com.hrznstudio.titanium.module.DeferredRegistryHelper;
import com.hrznstudio.titanium.tab.TitaniumTab;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.client.extensions.common.IClientFluidExtensions;
import net.neoforged.neoforge.registries.DeferredHolder;

import javax.annotation.Nullable;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class TitaniumFluidInstance {
    private static final List<TitaniumFluidInstance> INSTANCES = new CopyOnWriteArrayList<>();

    private DeferredHolder<Fluid, Fluid> sourceFluid;
    private DeferredHolder<Item, Item> bucketFluid;
    private DeferredHolder<Block, Block> blockFluid;
    private final String fluid;
    private final IClientFluidExtensions renderProperties;

    public TitaniumFluidInstance(DeferredRegistryHelper helper, String fluid, Fluid.Properties fluidProperties, IClientFluidExtensions renderProperties, @Nullable TitaniumTab group) {
        this.fluid = fluid;
        this.renderProperties = renderProperties;
        INSTANCES.add(this);
        this.sourceFluid = helper.registerGeneric(Registries.FLUID, fluid, () -> new TitaniumFluid(this, fluidProperties.descriptionId(Util.makeDescriptionId("fluid_type", this.sourceFluid.getId())).explosionResistance(1).bucketItem(this.bucketFluid.key())));
        this.bucketFluid = helper.registerGeneric(Registries.ITEM, fluid + "_bucket", () -> {
            var item = new BucketItem(this.sourceFluid.get(), DeferredRegistryHelper.applyItemRegistrationId(new Item.Properties()).craftRemainder(Items.BUCKET).stacksTo(1));
            if (group != null) group.getTabList().add(item);
            return item;
        });
        this.blockFluid = helper.registerGeneric(Registries.BLOCK, fluid, () -> new LiquidBlock((FlowingFluid) sourceFluid.get(), DeferredRegistryHelper.applyBlockRegistrationId(Block.Properties.of()).mapColor(MapColor.WATER).replaceable().noCollision().strength(100.0F).pushReaction(PushReaction.POPPED).noLootTable().liquid().noSound()));
    }

    public DeferredHolder<Fluid, Fluid>  getSourceFluid() {
        return sourceFluid;
    }

    public DeferredHolder<Item, Item> getBucketFluid() {
        return bucketFluid;
    }

    public DeferredHolder<Block, Block> getBlockFluid() {
        return blockFluid;
    }

    public String getFluid() {
        return fluid;
    }

    public static List<TitaniumFluidInstance> getInstances() {
        return List.copyOf(INSTANCES);
    }

    public IClientFluidExtensions getRenderProperties() {
        return renderProperties;
    }

    @Nullable
    public TitaniumFluidRenderProperties getFluidRenderProperties() {
        return renderProperties instanceof TitaniumFluidRenderProperties properties ? properties : null;
    }
}
