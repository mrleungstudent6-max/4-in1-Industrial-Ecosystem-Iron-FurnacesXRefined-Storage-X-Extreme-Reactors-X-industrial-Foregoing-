package industrialnexus.neo.neoforge.common;

import com.mojang.serialization.MapCodec;
import industrialnexus.neo.bus.api.IEventBus;
import industrialnexus.neo.neoforge.registries.NeoForgeRegistries;
import industrialnexus.neo.neoforge.attachment.AttachmentType;
import industrialnexus.neo.neoforge.common.util.ValueIOSerializable;
import industrialnexus.neo.neoforge.common.conditions.*;
import industrialnexus.neo.neoforge.fluids.BaseFlowingFluid;
import industrialnexus.neo.neoforge.fluids.FluidType;
import industrialnexus.neo.neoforge.fluids.crafting.*;
import industrialnexus.neo.neoforge.fluids.crafting.display.*;
import industrialnexus.neo.neoforge.registries.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.material.Fluid;

/** The small part of the content of NeoForge that the bundled mods use. */
public final class NeoForgeMod {
    private static final DeferredRegister<FluidIngredientType<?>> INGREDIENTS = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_INGREDIENT_TYPES, "neoforge");
    private static final DeferredRegister<MapCodec<? extends ICondition>> CONDITIONS = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, "neoforge");
    private static final DeferredRegister<SlotDisplay.Type<?>> DISPLAYS = DeferredRegister.create(BuiltInRegistries.SLOT_DISPLAY, "industrialnexus");
    private static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, "industrialnexus");
    private static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(BuiltInRegistries.FLUID, "industrialnexus");

    public static final DeferredHolder<FluidIngredientType<?>, FluidIngredientType<SimpleFluidIngredient>> SIMPLE_FLUID_INGREDIENT_TYPE =
            INGREDIENTS.register("simple", () -> FluidIngredientCodecs.simpleType());
    public static final DeferredHolder<SlotDisplay.Type<?>, SlotDisplay.Type<FluidSlotDisplay>> FLUID_SLOT_DISPLAY =
            DISPLAYS.register("fluid", () -> new SlotDisplay.Type<>(FluidSlotDisplay.MAP_CODEC, FluidSlotDisplay.STREAM_CODEC));
    public static final DeferredHolder<SlotDisplay.Type<?>, SlotDisplay.Type<FluidStackSlotDisplay>> FLUID_STACK_SLOT_DISPLAY =
            DISPLAYS.register("fluid_stack", () -> new SlotDisplay.Type<>(FluidStackSlotDisplay.MAP_CODEC, FluidStackSlotDisplay.STREAM_CODEC));
    public static final DeferredHolder<SlotDisplay.Type<?>, SlotDisplay.Type<FluidTagSlotDisplay>> FLUID_TAG_SLOT_DISPLAY =
            DISPLAYS.register("fluid_tag", () -> new SlotDisplay.Type<>(FluidTagSlotDisplay.MAP_CODEC, FluidTagSlotDisplay.STREAM_CODEC));
    /** Milk as a fluid. Vanilla has none, so it is always added here; it has no block in the world. */
    public static final DeferredHolder<Fluid, Fluid> MILK = DeferredHolder.create(BuiltInRegistries.FLUID.key(), ResourceLocation.fromNamespaceAndPath("industrialnexus", "milk"));
    public static final DeferredHolder<FluidType, FluidType> MILK_TYPE = FLUID_TYPES.register("milk", () -> new FluidType(FluidType.Properties.create().descriptionId("fluid.industrialnexus.milk").density(1024).viscosity(1024)));

    /** The game complains about a registry with nothing in it, which this one is when the modules that use it are off. */
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, "industrialnexus");

    static {
        ATTACHMENTS.register("none", () -> AttachmentType.serializable(() -> (ValueIOSerializable) null).build());
        CONDITIONS.register("mod_loaded", () -> ModLoadedCondition.CODEC);
        CONDITIONS.register("not", () -> NotCondition.CODEC);
        CONDITIONS.register("registered", () -> RegisteredCondition.CODEC);
        CONDITIONS.register("tag_empty", () -> TagEmptyCondition.CODEC);
        FLUIDS.register("milk", () -> new BaseFlowingFluid.Source(new BaseFlowingFluid.Properties(MILK_TYPE, MILK, MILK).bucket(() -> Items.MILK_BUCKET)));
    }

    private NeoForgeMod() {}

    /** NeoForge adds milk only when a mod asks for it. */
    public static void enableMilkFluid() {}

    public static void register(IEventBus bus) {
        INGREDIENTS.register(bus);
        CONDITIONS.register(bus);
        DISPLAYS.register(bus);
        FLUID_TYPES.register(bus);
        FLUIDS.register(bus);
        ATTACHMENTS.register(bus);
    }
}
