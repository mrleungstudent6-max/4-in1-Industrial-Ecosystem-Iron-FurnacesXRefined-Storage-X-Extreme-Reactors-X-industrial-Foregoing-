package industrialnexus.neo.neoforge.common;

import com.mojang.serialization.MapCodec;
import industrialnexus.neo.bus.api.IEventBus;
import industrialnexus.neo.neoforge.attachment.AttachmentType;
import industrialnexus.neo.neoforge.common.conditions.*;
import industrialnexus.neo.neoforge.fluids.BaseFlowingFluid;
import industrialnexus.neo.neoforge.fluids.FluidType;
import industrialnexus.neo.neoforge.fluids.crafting.*;
import industrialnexus.neo.neoforge.registries.DeferredHolder;
import industrialnexus.neo.neoforge.registries.DeferredRegister;
import industrialnexus.neo.neoforge.registries.NeoForgeRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;

/** The small part of the content of NeoForge that the bundled mods use. */
public final class NeoForgeMod {
    private static final DeferredRegister<FluidIngredientType<?>> INGREDIENTS = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES, "neoforge");
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, "neoforge");
    private static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, "industrialnexus");
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, "industrialnexus");
    /** The game complains about a registry with nothing in it, which this one is when the modules that use it are off. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, "industrialnexus");

    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<SingleFluidIngredient>> SINGLE_FLUID_INGREDIENT_TYPE = INGREDIENTS.register("single", () -> new FluidIngredientType<>(SingleFluidIngredient.CODEC));
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<TagFluidIngredient>> TAG_FLUID_INGREDIENT_TYPE = INGREDIENTS.register("tag", () -> new FluidIngredientType<>(TagFluidIngredient.CODEC));
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<EmptyFluidIngredient>> EMPTY_FLUID_INGREDIENT_TYPE = INGREDIENTS.register("empty", () -> new FluidIngredientType<>(EmptyFluidIngredient.CODEC));
    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<CompoundFluidIngredient>> COMPOUND_FLUID_INGREDIENT_TYPE = INGREDIENTS.register("compound", () -> new FluidIngredientType<>(CompoundFluidIngredient.CODEC));

    /** Milk as a fluid. Vanilla has none, so it is always added here; it has no block in the world. */
    public static final DeferredHolder<Fluid, Fluid> MILK = DeferredHolder.create(BuiltInRegistries.FLUID.key(), ResourceLocation.fromNamespaceAndPath("industrialnexus", "milk"));
    public static final DeferredHolder<FluidType, FluidType> MILK_TYPE = FLUID_TYPES.register("milk", () -> new FluidType(FluidType.Properties.create().descriptionId("fluid.industrialnexus.milk").density(1024).viscosity(1024)));

    static {
        CONDITIONS.register("mod_loaded", () -> ModLoadedCondition.CODEC);
        CONDITIONS.register("not", () -> NotCondition.CODEC);
        CONDITIONS.register("item_exists", () -> ItemExistsCondition.CODEC);
        CONDITIONS.register("tag_empty", () -> TagEmptyCondition.CODEC);
        FLUIDS.register("milk", () -> new BaseFlowingFluid.Source(new BaseFlowingFluid.Properties(MILK_TYPE, MILK, MILK).bucket(() -> Items.MILK_BUCKET)));
    }

    private NeoForgeMod() {}

    /** NeoForge adds milk only when a mod asks for it. */
    public static void enableMilkFluid() {}

    public static void register(IEventBus bus) {
        INGREDIENTS.register(bus);
        CONDITIONS.register(bus);
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
        ATTACHMENTS.register(bus);
    }
}
