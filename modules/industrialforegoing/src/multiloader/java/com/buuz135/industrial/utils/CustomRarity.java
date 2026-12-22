package com.buuz135.industrial.utils;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Rarity;

/** Only NeoForge can add rarities. Here a frame has one of vanilla, and its name gets the right colour. */
public class CustomRarity {
    public record Entry(Rarity getValue) {}

    public static final Entry PITY = new Entry(Rarity.UNCOMMON);
    public static final Entry SIMPLE = new Entry(Rarity.RARE);
    public static final Entry ADVANCED = new Entry(Rarity.EPIC);
    public static final Entry SUPREME = new Entry(Rarity.COMMON);

    public static Component name(Component name, Rarity rarity) {
        return name.copy().withStyle(switch (rarity) {
            case UNCOMMON -> ChatFormatting.GREEN;
            case RARE -> ChatFormatting.AQUA;
            case EPIC -> ChatFormatting.LIGHT_PURPLE;
            case COMMON -> ChatFormatting.GOLD;
        });
    }
}
