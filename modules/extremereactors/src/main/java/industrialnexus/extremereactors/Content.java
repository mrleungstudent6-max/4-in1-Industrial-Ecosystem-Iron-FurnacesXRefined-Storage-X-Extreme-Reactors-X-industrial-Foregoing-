package industrialnexus.extremereactors;

import industrialnexus.extremereactors.recipe.SimpleRecipeSerializer;
import industrialnexus.extremereactors.block.CasingBlock;
import industrialnexus.extremereactors.block.DeviceBlock;
import industrialnexus.extremereactors.block.GlassBlock;
import industrialnexus.extremereactors.block.InnerBlock;
import industrialnexus.extremereactors.block.PartBlock;
import industrialnexus.extremereactors.block.WrenchItem;
import industrialnexus.extremereactors.entity.ComputerPortEntity;
import industrialnexus.extremereactors.entity.AccessPortEntity;
import industrialnexus.extremereactors.entity.ChargingPortEntity;
import industrialnexus.extremereactors.entity.ControlRodEntity;
import industrialnexus.extremereactors.entity.ControllerEntity;
import industrialnexus.extremereactors.entity.FluidInjectorEntity;
import industrialnexus.extremereactors.entity.FluidPortEntity;
import industrialnexus.extremereactors.entity.ItemPortEntity;
import industrialnexus.extremereactors.entity.PartEntity;
import industrialnexus.extremereactors.entity.PowerPortEntity;
import industrialnexus.extremereactors.entity.RedstonePortEntity;
import industrialnexus.extremereactors.entity.SimpleEntity;
import industrialnexus.extremereactors.net.PartMenu;
import industrialnexus.extremereactors.recipe.FluidizerRecipe;
import industrialnexus.extremereactors.recipe.ReprocessorRecipe;
import industrialnexus.extremereactors.mekanism.Mekanism;
import industrialnexus.extremereactors.mekanism.MekanismPortEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/** Everything this mod registers. All names are those of the original mod. */
public final class Content {
    private static final String ID = ExtremeReactors.ID;
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, ID);
    private static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, ID);
    private static final DeferredRegister<BlockEntityType<?>> ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<RecipeType<?>> RECIPE_TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, ID);
    private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final TagKey<Item> WRENCHES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "tools/wrench"));
    public static final TagKey<Fluid> STEAM_TAG = TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "steam"));

    public static final Map<Part, DeferredBlock<PartBlock>> PARTS = new LinkedHashMap<>();
    private static final List<Supplier<? extends Item>> GENERAL = new ArrayList<>();

    public static final Supplier<MenuType<PartMenu>> MENU = MENUS.register("part", () -> IMenuTypeExtension.create(PartMenu::new));

    // --- parts ---

    private static void part(Kind kind, Tier tier, PartType type, String name, BiFunction<Part, BlockBehaviour.Properties, PartBlock> factory,
                             UnaryOperator<BlockBehaviour.Properties> properties) {
        Part part = new Part(kind, tier, type);
        String id = tier.prefix + kind.id + name;
        DeferredBlock<PartBlock> block = BLOCKS.registerBlock(id, p -> factory.apply(part, properties.apply(p
                .mapColor(MapColor.METAL).sound(SoundType.METAL).requiresCorrectToolForDrops()
                .strength(tier == Tier.REINFORCED ? 6 : 3, 6).isValidSpawn((s, l, at, e) -> false))), BlockBehaviour.Properties.of());
        PARTS.put(part, block);
        // The original names the items of the energizer's ports with an underscore more than their blocks.
        ITEMS.registerItem(kind == Kind.ENERGIZER ? id.replace("portfe", "port_fe") : id,
                p -> new BlockItem(block.get(), p.overrideDescription(block.get().getDescriptionId())));
    }

    private static void device(Kind kind, Tier tier, PartType type, String name) {
        part(kind, tier, type, name, DeviceBlock::new, p -> p);
    }

    private static void port(Kind kind, Tier tier, PartType type, String name) {
        part(kind, tier, type, name, DeviceBlock.Port::new, p -> p);
    }

    private static void injector(Kind kind, PartType type, String name) {
        part(kind, Tier.NONE, type, name, DeviceBlock.Injector::new, p -> p);
    }

    private static void hull(Kind kind, Tier tier) {
        part(kind, tier, PartType.CASING, "casing", CasingBlock::new, p -> p);
        if (kind != Kind.ENERGIZER) {
            part(kind, tier, PartType.GLASS, "glass", GlassBlock::new, p -> p.sound(SoundType.GLASS).noOcclusion()
                    .isRedstoneConductor((s, l, q) -> false).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q) -> false));
        }
        part(kind, tier, PartType.CONTROLLER, "controller", DeviceBlock.Controller::new, p -> p);
    }

    static {
        for (Tier tier : new Tier[]{Tier.BASIC, Tier.REINFORCED}) {
            Kind kind = Kind.REACTOR;
            hull(kind, tier);
            part(kind, tier, PartType.FUEL_ROD, "fuelrod", InnerBlock.FuelRod::new, p -> p.sound(SoundType.GLASS).noOcclusion());
            device(kind, tier, PartType.CONTROL_ROD, "controlrod");
            port(kind, tier, PartType.SOLID_ACCESS_PORT, "solidaccessport");
            if (tier == Tier.REINFORCED) {
                port(kind, tier, PartType.FLUID_ACCESS_PORT, "fluidaccessport");
                port(kind, tier, PartType.FLUID_PORT_ACTIVE, "fluidport_forge_active");
                port(kind, tier, PartType.FLUID_PORT, "fluidport_forge_passive");
                part(kind, tier, PartType.MEKANISM_PORT, "fluidport_mekanism_passive", DeviceBlock.Injector::new, p -> p);
                device(kind, tier, PartType.CREATIVE_SOURCE, "creativewatergenerator");
                device(kind, tier, PartType.COMPUTER_PORT, "computerport");
            }
            generator(kind, tier);
        }
        for (Tier tier : new Tier[]{Tier.BASIC, Tier.REINFORCED}) {
            Kind kind = Kind.TURBINE;
            hull(kind, tier);
            device(kind, tier, PartType.BEARING, "rotorbearing");
            part(kind, tier, PartType.SHAFT, "rotorshaft", InnerBlock.Shaft::new, p -> p.noOcclusion());
            part(kind, tier, PartType.BLADE, "rotorblade", InnerBlock.Blade::new, p -> p.noOcclusion());
            port(kind, tier, PartType.FLUID_PORT_ACTIVE, "fluidport_forge_active");
            port(kind, tier, PartType.FLUID_PORT, "fluidport_forge_passive");
            device(kind, tier, PartType.CREATIVE_SOURCE, "creativesteamgenerator");
            if (tier == Tier.REINFORCED) {
                device(kind, tier, PartType.COMPUTER_PORT, "computerport");
            }
            generator(kind, tier);
        }
        hull(Kind.REPROCESSOR, Tier.NONE);
        injector(Kind.REPROCESSOR, PartType.SOLID_INJECTOR, "wasteinjector");
        injector(Kind.REPROCESSOR, PartType.FLUID_INJECTOR, "fluidinjector");
        injector(Kind.REPROCESSOR, PartType.OUTPUT_PORT, "outputport");
        device(Kind.REPROCESSOR, Tier.NONE, PartType.POWER_PORT, "powerport");
        device(Kind.REPROCESSOR, Tier.NONE, PartType.COLLECTOR, "collector");
        hull(Kind.FLUIDIZER, Tier.NONE);
        injector(Kind.FLUIDIZER, PartType.SOLID_INJECTOR, "solidinjector");
        injector(Kind.FLUIDIZER, PartType.FLUID_INJECTOR, "fluidinjector");
        injector(Kind.FLUIDIZER, PartType.OUTPUT_PORT, "outputport");
        device(Kind.FLUIDIZER, Tier.NONE, PartType.POWER_PORT, "powerport");
        part(Kind.ENERGIZER, Tier.NONE, PartType.CELL, "cell", InnerBlock::new, p -> p);
        hull(Kind.ENERGIZER, Tier.NONE);
        port(Kind.ENERGIZER, Tier.NONE, PartType.POWER_PORT, "powerportfe");
        port(Kind.ENERGIZER, Tier.NONE, PartType.POWER_PORT_ACTIVE, "powerportfe_active");
        device(Kind.ENERGIZER, Tier.NONE, PartType.CHARGING_PORT, "chargingportfe");
        device(Kind.ENERGIZER, Tier.NONE, PartType.STATUS, "status");
        device(Kind.ENERGIZER, Tier.NONE, PartType.COMPUTER_PORT, "computerport");
    }

    private static void generator(Kind kind, Tier tier) {
        device(kind, tier, PartType.POWER_PORT_ACTIVE, "powertapfe_active");
        device(kind, tier, PartType.POWER_PORT, "powertapfe_passive");
        part(kind, tier, PartType.REDSTONE_PORT, "redstoneport", DeviceBlock.Redstone::new, p -> p);
        device(kind, tier, PartType.CHARGING_PORT, "chargingportfe");
    }

    // --- block entities ---

    /** Which parts share a block entity. */
    private enum Entity {
        CONTROLLER(ControllerEntity::new),
        POWER_PORT(PowerPortEntity::new),
        FLUID_PORT(FluidPortEntity::new),
        SOLID_ACCESS_PORT(AccessPortEntity.Solid::new),
        FLUID_ACCESS_PORT(AccessPortEntity.Liquid::new),
        CONTROL_ROD(ControlRodEntity::new),
        REDSTONE_PORT(RedstonePortEntity::new),
        CHARGING_PORT(ChargingPortEntity::new),
        ITEM_PORT(ItemPortEntity::new),
        FLUID_INJECTOR(FluidInjectorEntity::new),
        SIMPLE(SimpleEntity::new),
        STATUS(SimpleEntity::new),
        COMPUTER_PORT(ComputerPortEntity::new),
        MEKANISM_PORT(MekanismPortEntity::new);

        final BiFunction<BlockPos, BlockState, PartEntity> factory;
        final DeferredHolder<BlockEntityType<?>, BlockEntityType<PartEntity>> type;

        Entity(BiFunction<BlockPos, BlockState, PartEntity> factory) {
            this.factory = factory;
            this.type = ENTITIES.register(name().toLowerCase(java.util.Locale.ROOT), () -> new BlockEntityType<>(factory::apply,
                    PARTS.entrySet().stream().filter(e -> of(e.getKey()) == this).map(e -> (Block) e.getValue().get()).toArray(Block[]::new)));
        }

        static Entity of(Part part) {
            return switch (part.type()) {
                case CONTROLLER -> CONTROLLER;
                case POWER_PORT, POWER_PORT_ACTIVE -> POWER_PORT;
                case FLUID_PORT, FLUID_PORT_ACTIVE -> FLUID_PORT;
                case OUTPUT_PORT -> part.kind() == Kind.FLUIDIZER ? FLUID_PORT : ITEM_PORT;
                case SOLID_INJECTOR -> ITEM_PORT;
                case FLUID_INJECTOR -> FLUID_INJECTOR;
                case SOLID_ACCESS_PORT -> SOLID_ACCESS_PORT;
                case FLUID_ACCESS_PORT -> FLUID_ACCESS_PORT;
                case CONTROL_ROD -> CONTROL_ROD;
                case REDSTONE_PORT -> REDSTONE_PORT;
                case CHARGING_PORT -> CHARGING_PORT;
                case BEARING, COLLECTOR, CREATIVE_SOURCE -> SIMPLE;
                case STATUS -> STATUS;
                case COMPUTER_PORT -> COMPUTER_PORT;
                case MEKANISM_PORT -> MEKANISM_PORT;
                case CASING, GLASS, FUEL_ROD, SHAFT, BLADE, CELL -> null;
            };
        }
    }

    public static BlockEntityType<PartEntity> entityType(Part part) {
        return Entity.of(part).type.get();
    }

    /** The block entity shared by the parts of this type. */
    public static BlockEntityType<PartEntity> entityType(PartType type) {
        return entityType(PARTS.keySet().stream().filter(part -> part.type() == type).findFirst().orElseThrow());
    }

    public static PartEntity entityFor(Part part, BlockPos pos, BlockState state) {
        return Entity.of(part).factory.apply(pos, state);
    }

    public static List<BlockEntityType<PartEntity>> entityTypes() {
        return java.util.Arrays.stream(Entity.values()).map(e -> e.type.get()).toList();
    }

    // --- materials ---

    private static final Map<String, MapColor> METALS = new LinkedHashMap<>();

    static {
        METALS.put("yellorium", MapColor.COLOR_YELLOW);
        METALS.put("cyanite", MapColor.COLOR_LIGHT_BLUE);
        METALS.put("graphite", MapColor.COLOR_GRAY);
        METALS.put("blutonium", MapColor.COLOR_PURPLE);
        METALS.put("magentite", MapColor.COLOR_MAGENTA);
        METALS.put("ludicrite", MapColor.COLOR_PURPLE);
        METALS.put("ridiculite", MapColor.COLOR_PINK);
        METALS.put("inanite", MapColor.COLOR_RED);
        METALS.put("insanite", MapColor.COLOR_RED);
        METALS.forEach((metal, color) -> GENERAL.add(ITEMS.registerSimpleItem(metal + "_ingot")));
        GENERAL.add(ITEMS.registerSimpleItem("raw_yellorium"));
        GENERAL.add(ITEMS.registerSimpleItem("anglesite_crystal"));
        GENERAL.add(ITEMS.registerSimpleItem("benitoite_crystal"));
        GENERAL.add(ITEMS.registerSimpleItem("energycore"));
        GENERAL.add(ITEMS.registerItem("wrench", p -> new WrenchItem(p.stacksTo(1))));
        METALS.forEach((metal, color) -> metal(metal + "_block", color));
        metal("raw_yellorium_block", MapColor.COLOR_YELLOW);
        ore("yellorite_ore", SoundType.STONE, 3, 0, 0);
        ore("deepslate_yellorite_ore", SoundType.DEEPSLATE, 4.5f, 0, 0);
        ore("anglesite_ore", SoundType.STONE, 3, 3, 5);
        ore("benitoite_ore", SoundType.STONE, 3, 3, 5);
    }

    private static void metal(String name, MapColor color) {
        GENERAL.add(ITEMS.registerSimpleBlockItem(BLOCKS.registerBlock(name, p -> new net.minecraft.world.level.block.Block(p.mapColor(color).sound(SoundType.METAL)
                .requiresCorrectToolForDrops().strength(5, 6)), BlockBehaviour.Properties.of())));
    }

    private static void ore(String name, SoundType sound, float hardness, int minXp, int maxXp) {
        GENERAL.add(ITEMS.registerSimpleBlockItem(BLOCKS.registerBlock(name, p -> new DropExperienceBlock(UniformInt.of(minXp, maxXp),
                p.mapColor(MapColor.STONE).sound(sound).requiresCorrectToolForDrops().strength(hardness, 3)), BlockBehaviour.Properties.of())));
    }

    // --- fluids ---

    public record FluidSet(String name, int color, Supplier<FluidType> type, Supplier<FlowingFluid> source, Supplier<FlowingFluid> flowing,
                           Supplier<LiquidBlock> block, DeferredItem<BucketItem> bucket) {
    }

    public static final List<FluidSet> FLUID_SETS = new ArrayList<>();
    public static final FluidSet STEAM = fluid("steam", 0xffffff, "steam", p -> p.density(1).lightLevel(6).temperature(100)
            .fallDistanceModifier(0.1f).pathType(PathType.WALKABLE), true);

    static {
        for (Reactant reactant : new Reactant[]{Reactant.YELLORIUM, Reactant.CYANITE, Reactant.BLUTONIUM, Reactant.MAGENTITE,
                Reactant.VERDERIUM, Reactant.ROSSINITE}) {
            fluid(reactant.id, reactant.color, p -> p.density(1500).lightLevel(6).temperature(800));
        }
        fluid("cryomisi", 0xf5002d, p -> p.density(1000).lightLevel(6));
        fluid("tangerium", 0xcf463b, p -> p.density(1500).lightLevel(5));
        fluid("redfrigium", 0xfcb3c1, p -> p.density(1500).lightLevel(8));
    }

    private static FluidSet fluid(String name, int color, UnaryOperator<FluidType.Properties> properties) {
        return fluid(name, color, name + "_fluid", properties, false);
    }

    private static FluidSet fluid(String name, int color, String blockName, UnaryOperator<FluidType.Properties> properties, boolean gas) {
        FluidSet[] self = new FluidSet[1];
        Supplier<FluidType> type = FLUID_TYPES.register(name, () -> new FluidType(properties.apply(FluidType.Properties.create()
                .descriptionId("fluid." + ID + "." + name).canDrown(false).canSwim(false).canExtinguish(false).canConvertToSource(false)
                .supportsBoating(false).canHydrate(false).canPushEntity(!gas)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))));
        Supplier<BaseFlowingFluid.Properties> fluidProperties = () -> new BaseFlowingFluid.Properties(type, self[0].source, self[0].flowing)
                .bucket(self[0].bucket).block(self[0].block);
        Supplier<FlowingFluid> source = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(fluidProperties.get()));
        Supplier<FlowingFluid> flowing = FLUIDS.register(name + "_flowing", () -> new BaseFlowingFluid.Flowing(fluidProperties.get()));
        Supplier<LiquidBlock> block = BLOCKS.registerBlock(blockName, p -> new LiquidBlock(source.get(), p.noCollission()
                .strength(100).noLootTable().replaceable().liquid().pushReaction(PushReaction.DESTROY).sound(SoundType.EMPTY).lightLevel(s -> gas ? 6 : 5)), BlockBehaviour.Properties.of());
        DeferredItem<BucketItem> bucket = ITEMS.registerItem(name + "_bucket", p -> new BucketItem(source.get(),
                p.craftRemainder(Items.BUCKET).stacksTo(1)));
        GENERAL.add(bucket);
        self[0] = new FluidSet(name, color, type, source, flowing, block, bucket);
        FLUID_SETS.add(self[0]);
        return self[0];
    }

    // --- recipes ---

    public static final Supplier<RecipeType<ReprocessorRecipe>> REPROCESSOR_RECIPE = recipe("reprocessor");
    public static final Supplier<RecipeType<FluidizerRecipe.Solid>> FLUIDIZER_SOLID_RECIPE = recipe("fluidizersolid");
    public static final Supplier<RecipeType<FluidizerRecipe.SolidMix>> FLUIDIZER_SOLID_MIX_RECIPE = recipe("fluidizersolidmixing");
    public static final Supplier<RecipeType<FluidizerRecipe.FluidMix>> FLUIDIZER_FLUID_MIX_RECIPE = recipe("fluidizerfluidmixing");
    public static final Supplier<RecipeSerializer<ReprocessorRecipe>> REPROCESSOR_SERIALIZER =
            SERIALIZERS.register("reprocessor", () -> new SimpleRecipeSerializer<>(ReprocessorRecipe.CODEC, ReprocessorRecipe.STREAM));
    public static final Supplier<RecipeSerializer<FluidizerRecipe.Solid>> FLUIDIZER_SOLID_SERIALIZER =
            SERIALIZERS.register("fluidizersolid", () -> new SimpleRecipeSerializer<>(FluidizerRecipe.Solid.CODEC, FluidizerRecipe.Solid.STREAM));
    public static final Supplier<RecipeSerializer<FluidizerRecipe.SolidMix>> FLUIDIZER_SOLID_MIX_SERIALIZER =
            SERIALIZERS.register("fluidizersolidmixing", () -> new SimpleRecipeSerializer<>(FluidizerRecipe.SolidMix.CODEC, FluidizerRecipe.SolidMix.STREAM));
    public static final Supplier<RecipeSerializer<FluidizerRecipe.FluidMix>> FLUIDIZER_FLUID_MIX_SERIALIZER =
            SERIALIZERS.register("fluidizerfluidmixing", () -> new SimpleRecipeSerializer<>(FluidizerRecipe.FluidMix.CODEC, FluidizerRecipe.FluidMix.STREAM));

    private static <T extends Recipe<?>> Supplier<RecipeType<T>> recipe(String name) {
        return RECIPE_TYPES.register(name, () -> RecipeType.simple(ExtremeReactors.id(name)));
    }

    // --- creative tabs ---

    static {
        tab("general", () -> new ItemStack(item("yellorium_ingot")), () -> {
            List<Item> items = new ArrayList<>(GENERAL.stream().map(s -> (Item) s.get()).toList());
            items.addAll(partItems(k -> !k.tiered()));
            return items;
        });
        tab("reactor", () -> new ItemStack(item("reinforced_reactorcontroller")), () -> partItems(k -> k == Kind.REACTOR));
        tab("turbine", () -> new ItemStack(item("reinforced_turbinecontroller")), () -> partItems(k -> k == Kind.TURBINE));
    }

    private static List<Item> partItems(java.util.function.Predicate<Kind> kinds) {
        // The port for Mekanism has no use and no recipe without Mekanism.
        return PARTS.entrySet().stream().filter(e -> kinds.test(e.getKey().kind()))
                .filter(e -> e.getKey().type() != PartType.MEKANISM_PORT || Mekanism.works())
               .map(e -> e.getValue().asItem()).toList();
    }

    private static void tab(String name, Supplier<ItemStack> icon, Supplier<List<Item>> items) {
        TABS.register(name, () -> CreativeModeTab.builder().title(Component.translatable("itemGroup." + ID + "." + name)).icon(icon)
                .displayItems((parameters, output) -> items.get().forEach(output::accept)).build());
    }

    public static Item item(String name) {
        return BuiltInRegistries.ITEM.getValue(ExtremeReactors.id(name));
    }

    static void register(IEventBus bus) {
        Entity.values(); // adds the block entities
        for (DeferredRegister<?> register : List.of(BLOCKS, ITEMS, FLUID_TYPES, FLUIDS, ENTITIES, MENUS, RECIPE_TYPES, SERIALIZERS, TABS)) {
            register.register(bus);
        }
    }

    private Content() {
    }
}
