package industrialnexus.older;

import net.minecraft.core.DefaultedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

public final class BuiltInRegistries {
    public static final Registry<? extends Registry<?>> REGISTRY = Registry.REGISTRY;
    public static final Registry<Attribute> ATTRIBUTE = Registry.ATTRIBUTE;
    public static final DefaultedRegistry<Block> BLOCK = Registry.BLOCK;
    public static final Registry<BlockEntityType<?>> BLOCK_ENTITY_TYPE = Registry.BLOCK_ENTITY_TYPE;
    public static final Registry<Enchantment> ENCHANTMENT = Registry.ENCHANTMENT;
    public static final DefaultedRegistry<EntityType<?>> ENTITY_TYPE = Registry.ENTITY_TYPE;
    public static final DefaultedRegistry<Fluid> FLUID = Registry.FLUID;
    public static final DefaultedRegistry<Item> ITEM = Registry.ITEM;
    public static final Registry<LootItemFunctionType> LOOT_FUNCTION_TYPE = Registry.LOOT_FUNCTION_TYPE;
    public static final Registry<MenuType<?>> MENU = Registry.MENU;
    public static final Registry<MobEffect> MOB_EFFECT = Registry.MOB_EFFECT;
    public static final DefaultedRegistry<Potion> POTION = Registry.POTION;
    public static final Registry<RecipeSerializer<?>> RECIPE_SERIALIZER = Registry.RECIPE_SERIALIZER;
    public static final Registry<RecipeType<?>> RECIPE_TYPE = Registry.RECIPE_TYPE;
    public static final Registry<SoundEvent> SOUND_EVENT = Registry.SOUND_EVENT;
    /** The game keeps its tabs in an array here. */
    public static final Registry<CreativeModeTab> CREATIVE_MODE_TAB = Tabs.registry();

    private BuiltInRegistries() {}
}
