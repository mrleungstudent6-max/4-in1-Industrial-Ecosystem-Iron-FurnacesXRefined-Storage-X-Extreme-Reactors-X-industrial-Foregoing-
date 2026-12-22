/*
 * This file is part of Industrial Foregoing.
 *
 * Copyright 2021, Buuz135
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in the
 * Software without restriction, including without limitation the rights to use, copy,
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software,
 * and to permit persons to whom the Software is furnished to do so, subject to the
 * following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies
 * or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE,
 * ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.buuz135.industrial.fluid;




import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.TypedInstance;
import com.buuz135.industrial.utils.IFAttachments;
import com.buuz135.industrial.utils.ItemStackUtils;
import com.hrznstudio.titanium.util.TagUtil;

import java.util.HashMap;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;

public class OreTitaniumFluidType {

    public static HashMap<String, TagKey<Item>> TAG_CACHE = new HashMap<>();

    public static FluidStack getFluidWithTag(OreFluidInstance fluidInstance, int amount, Identifier itemITag) {
        FluidStack stack = new FluidStack(fluidInstance.getSourceFluid(), amount);
        stack.set(IFAttachments.ORE_FLUID_TAG, itemITag.toString());
        return stack;
    }

    public static String getFluidTag(FluidStack stack) {
        return stack.getOrDefault(IFAttachments.ORE_FLUID_TAG, "");
    }

    public static boolean isValid(Identifier resourceLocation) {
        TagKey<Item> key = TagUtil.getItemTag(Identifier.fromNamespaceAndPath("c", "dusts/" + resourceLocation.toString().replace("c:raw_materials/", "")));
        return !TagUtil.getAllEntries(BuiltInRegistries.ITEM, key).isEmpty();
    }

    public static ItemStack getOutputDust(FluidStack stack) {
        String tag = getFluidTag(stack);
        if (TAG_CACHE.containsKey(tag)) {
            return TagUtil.getItemWithPreference(TAG_CACHE.get(tag));
        }
        var itemTag = TagUtil.getItemTag(Identifier.parse(tag.replace("c:raw_materials/", "c:dusts/")));
        TAG_CACHE.put(tag, itemTag);
        return TagUtil.getItemWithPreference(itemTag);
    }

    public static class Client implements FluidTintSource {

        @Override
        public int color(FluidState state) {
            return -1;
        }

        @Override
        public <T extends TypedInstance<Fluid> & DataComponentGetter> int colorAsStack(T stack) {
            String tag = stack.get(IFAttachments.ORE_FLUID_TAG);
            if (Minecraft.getInstance().level != null && tag != null) {
                List<Item> items = TagUtil.getAllEntries(BuiltInRegistries.ITEM, TagUtil.getItemTag(Identifier.parse(tag.replace("c:raw_materials/", "c:dusts/")))).stream().toList();
                if (items.size() > 0) {
                    return net.minecraft.util.ARGB.opaque(ItemStackUtils.getColor(new ItemStack(items.get(0))));
                }
            }
            return 0xFFFFFFFF;
        }

    }
}
