package industrialnexus.older;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

public final class Registries {
    public static final ResourceKey<Registry<Biome>> BIOME = Registry.BIOME_REGISTRY;
    public static final ResourceKey<Registry<Block>> BLOCK = Registry.BLOCK_REGISTRY;
    public static final ResourceKey<Registry<BlockEntityType<?>>> BLOCK_ENTITY_TYPE = Registry.BLOCK_ENTITY_TYPE_REGISTRY;
    public static final ResourceKey<Registry<CreativeModeTab>> CREATIVE_MODE_TAB = ResourceKey.createRegistryKey(new ResourceLocation("creative_mode_tab"));
    public static final ResourceKey<Registry<DamageType>> DAMAGE_TYPE = ResourceKey.createRegistryKey(new ResourceLocation("damage_type"));
    public static final ResourceKey<Registry<Level>> DIMENSION = Registry.DIMENSION_REGISTRY;
    public static final ResourceKey<Registry<DimensionType>> DIMENSION_TYPE = Registry.DIMENSION_TYPE_REGISTRY;
    public static final ResourceKey<Registry<Enchantment>> ENCHANTMENT = Registry.ENCHANTMENT_REGISTRY;
    public static final ResourceKey<Registry<EntityType<?>>> ENTITY_TYPE = Registry.ENTITY_TYPE_REGISTRY;
    public static final ResourceKey<Registry<Fluid>> FLUID = Registry.FLUID_REGISTRY;
    public static final ResourceKey<Registry<Item>> ITEM = Registry.ITEM_REGISTRY;
    public static final ResourceKey<Registry<LootItemFunctionType>> LOOT_FUNCTION_TYPE = Registry.LOOT_FUNCTION_REGISTRY;
    public static final ResourceKey<Registry<MenuType<?>>> MENU = Registry.MENU_REGISTRY;
    public static final ResourceKey<Registry<PlacedFeature>> PLACED_FEATURE = Registry.PLACED_FEATURE_REGISTRY;
    public static final ResourceKey<Registry<Potion>> POTION = Registry.POTION_REGISTRY;
    public static final ResourceKey<Registry<RecipeSerializer<?>>> RECIPE_SERIALIZER = Registry.RECIPE_SERIALIZER_REGISTRY;
    public static final ResourceKey<Registry<RecipeType<?>>> RECIPE_TYPE = Registry.RECIPE_TYPE_REGISTRY;
    public static final ResourceKey<Registry<SoundEvent>> SOUND_EVENT = Registry.SOUND_EVENT_REGISTRY;
    public static final ResourceKey<Registry<Structure>> STRUCTURE = Registry.STRUCTURE_REGISTRY;

    private Registries() {}
}
