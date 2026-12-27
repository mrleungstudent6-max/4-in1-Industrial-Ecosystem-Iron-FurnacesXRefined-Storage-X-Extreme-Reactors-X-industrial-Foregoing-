package com.buuz135.industrial.block; // Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.2/1.21.3.

import java.util.List;
import com.buuz135.industrial.block.core.FluidExtractorBlock;
import com.buuz135.industrial.block.resourceproduction.WaterCondensatorBlock;
import com.hrznstudio.titanium.module.DeferredRegistryHelper;
import com.hrznstudio.titanium.tab.TitaniumTab;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import javax.annotation.Nullable;
import java.util.function.Consumer;

public class IndustrialBlockItem extends BlockItem{
    private TitaniumTab group;

    public IndustrialBlockItem(Block blockIn, TitaniumTab group) {
        super(blockIn, DeferredRegistryHelper.applyItemRegistrationId(new Item.Properties().useBlockDescriptionPrefix()));
        this.group = group;
    }


    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> nexusLines, TooltipFlag flag) {
        Consumer<Component> tooltip = nexusLines::add;
        super.appendHoverText(stack, context, nexusLines, flag);
        if (getBlock() instanceof FluidExtractorBlock || getBlock() instanceof WaterCondensatorBlock) {
            tooltip.accept(Component.translatable("text.industrialforegoing.tooltip.power_optional").withStyle(ChatFormatting.GOLD));
        }
    }

    @Nullable
    @Override
    public String getCreatorModId(ItemStack itemStack) {
        return Component.translatable("itemGroup.industrialforegoing_" + this.group.getIdentifier().getPath()).getString();
    }
}
