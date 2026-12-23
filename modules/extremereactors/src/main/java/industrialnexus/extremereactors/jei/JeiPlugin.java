package industrialnexus.extremereactors.jei;

import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.recipe.FluidizerRecipe;
import industrialnexus.extremereactors.recipe.MachineRecipe;
import industrialnexus.extremereactors.recipe.ReprocessorRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.gui.placement.HorizontalAlignment;
import mezz.jei.api.registration.IModIngredientRegistration;
import industrialnexus.extremereactors.Reactant;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.List;

/** Shows the recipes of the reprocessor and the fluidizer in JEI. */
@mezz.jei.api.JeiPlugin
public final class JeiPlugin implements IModPlugin {
    /** How much of a fluid JEI calls a millibucket on this mod loader. */
    private static final long FLUID = net.neoforged.fml.ModList.get().isLoaded("fabricloader") ? 81 : 1;

    private interface Layout<T> {
        void slots(IRecipeLayoutBuilder builder, T recipe);
    }

    private static final class Category<T extends MachineRecipe> extends AbstractRecipeCategory<RecipeHolder<T>> {
        private final Layout<T> layout;
        private final java.util.function.ToIntFunction<T> ticks;

        Category(IGuiHelper gui, RecipeType<T> type, String machine, String title, java.util.function.ToIntFunction<T> ticks, Layout<T> layout) {
            super(mezz.jei.api.recipe.RecipeType.createFromVanilla(type), Component.translatable("compat.bigreactors.jei." + machine + ".recipecategory." + title),
                    gui.createDrawableItemLike(Content.item(machine + "controller")), 120, 34);
            this.layout = layout;
            this.ticks = ticks;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<T> recipe, IFocusGroup focuses) {
            layout.slots(builder, recipe.value());
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, RecipeHolder<T> recipe, IFocusGroup focuses) {
            builder.addAnimatedRecipeArrow(ticks.applyAsInt(recipe.value())).setPosition(56, 9);
        }
    }

    /** One line of the tables about reactants and coolants: what goes in, what it is worth, and what comes out. */
    private record Entry(Object input, Object output, List<Component> notes) {
    }

    private static mezz.jei.api.recipe.RecipeType<Entry> table(String name) {
        return mezz.jei.api.recipe.RecipeType.create(ExtremeReactors.ID, "jei_" + name, Entry.class);
    }

    private static final mezz.jei.api.recipe.RecipeType<Entry> REACTIONS = table("reactions");
    private static final mezz.jei.api.recipe.RecipeType<Entry> SOLIDS = table("reactantsmappings_solid");
    private static final mezz.jei.api.recipe.RecipeType<Entry> FLUIDS = table("reactantsmappings_fluid");
    private static final mezz.jei.api.recipe.RecipeType<Entry> VAPORIZATION = table("vaporizations");
    private static final mezz.jei.api.recipe.RecipeType<Entry> CONDENSATION = table("condensations");

    private static final class Table extends AbstractRecipeCategory<Entry> {
        Table(IGuiHelper gui, mezz.jei.api.recipe.RecipeType<Entry> type, String title, String icon) {
            super(type, Component.translatable("compat.bigreactors.jei." + title + ".recipecategory.title"),
                    gui.createDrawableItemLike(Content.item(icon)), 150, type == REACTIONS ? 64 : 42);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Entry entry, IFocusGroup focuses) {
            fill(builder.addInputSlot(37, 5).setStandardSlotBackground(), entry.input);
            fill(builder.addOutputSlot(97, 5).setStandardSlotBackground(), entry.output);
        }

        private static void fill(IRecipeSlotBuilder slot, Object content) {
            if (content instanceof Reactant reactant) {
                slot.addIngredient(ReactantType.INSTANCE, reactant);
            } else {
                for (Object one : (List<?>) content) {
                    if (one instanceof Fluid fluid) {
                        slot.setFluidRenderer(FLUID * 1000, false, 16, 16).addFluidStack(fluid, FLUID * 1000);
                    } else {
                        slot.addItemStack(new ItemStack((Item) one));
                    }
                }
            }
        }

        @Override
        public void createRecipeExtras(IRecipeExtrasBuilder builder, Entry entry, IFocusGroup focuses) {
            builder.addRecipeArrow().setPosition(63, 5);
            builder.addText(List.copyOf(entry.notes), 150, getHeight() - 26).setPosition(0, 27).setTextAlignment(HorizontalAlignment.CENTER)
                    .setColor(0xff404040).setShadow(false);
        }
    }

    private static List<Fluid> fluids(TagKey<Fluid> tag) {
        return BuiltInRegistries.FLUID.stream().filter(fluid -> fluid.builtInRegistryHolder().is(tag) && fluid.isSource(fluid.defaultFluidState())).toList();
    }

    private static Component note(String key, Object... values) {
        return Component.translatable("gui.bigreactors.rewrite." + key, values);
    }

    private static void addTables(IRecipeRegistration registration) {
        List<Entry> reactions = new ArrayList<>(), solids = new ArrayList<>(), melted = new ArrayList<>();
        for (Reactant reactant : Reactant.values()) {
            if (reactant.isFuel()) {
                reactions.add(new Entry(reactant, reactant.waste, List.of(note("jei.reactivity", reactant.reactivity),
                        note("jei.moderation", reactant.moderation), note("jei.absorption", reactant.absorption))));
            }
            for (int amount : new int[]{Reactant.INGOT, 9 * Reactant.INGOT}) {
                List<Item> items = BuiltInRegistries.ITEM.stream().filter(item -> reactant.amountIn(item) == amount).toList();
                if (!items.isEmpty()) {
                    solids.add(new Entry(items, reactant, List.of(note("jei.worth", amount))));
                }
            }
            List<Fluid> fluids = fluids(reactant.fluid);
            if (!fluids.isEmpty()) {
                melted.add(new Entry(fluids, reactant, List.of(note("jei.fluid_worth"))));
            }
        }
        registration.addRecipes(REACTIONS, reactions);
        registration.addRecipes(SOLIDS, solids);
        registration.addRecipes(FLUIDS, melted);
        registration.addRecipes(VAPORIZATION, List.of(new Entry(fluids(FluidTags.WATER), List.of(Content.STEAM.source().get()), List.of(note("jei.vaporization")))));
        registration.addRecipes(CONDENSATION, List.of(new Entry(fluids(Content.STEAM_TAG), List.of(Fluids.WATER), List.of(note("jei.condensation")))));
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        registration.register(ReactantType.INSTANCE, List.of(Reactant.values()), ReactantType.INSTANCE, ReactantType.INSTANCE, ReactantType.CODEC);
    }

    private static void input(IRecipeLayoutBuilder builder, int x, SizedIngredient ingredient) {
        builder.addInputSlot(x, 9).setStandardSlotBackground().addItemStacks(List.of(ingredient.getItems()));
    }

    private static void input(IRecipeLayoutBuilder builder, int x, SizedFluidIngredient ingredient) {
        IRecipeSlotBuilder slot = builder.addInputSlot(x, 9).setStandardSlotBackground().setFluidRenderer(FLUID * ingredient.amount(), false, 16, 16);
        for (FluidStack fluid : ingredient.getFluids()) {
            slot.addFluidStack(fluid.getFluid(), FLUID * ingredient.amount());
        };
    }

    private static void output(IRecipeLayoutBuilder builder, FluidStack result) {
        builder.addOutputSlot(96, 9).setStandardSlotBackground().setFluidRenderer(FLUID * result.getAmount(), false, 16, 16)
                .addFluidStack(result.getFluid(), FLUID * result.getAmount());
    }

    @Override
    public ResourceLocation getPluginUid() {
        return ExtremeReactors.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new Category<>(gui, Content.REPROCESSOR_RECIPE.get(), "reprocessor", "title", r -> ReprocessorRecipe.TICKS, (builder, recipe) -> {
                    input(builder, 6, recipe.waste());
                    input(builder, 28, recipe.fluid());
                    builder.addOutputSlot(96, 9).setStandardSlotBackground().addItemStack(recipe.result().copy());
                }),
                new Category<>(gui, Content.FLUIDIZER_SOLID_RECIPE.get(), "fluidizer", "solid.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 28, recipe.ingredient());
                    output(builder, recipe.result());
                }),
                new Category<>(gui, Content.FLUIDIZER_SOLID_MIX_RECIPE.get(), "fluidizer", "solidmixing.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 6, recipe.ingredient1());
                    input(builder, 28, recipe.ingredient2());
                    output(builder, recipe.result());
                }),
                new Category<>(gui, Content.FLUIDIZER_FLUID_MIX_RECIPE.get(), "fluidizer", "fluidmixing.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 6, recipe.ingredient1());
                    input(builder, 28, recipe.ingredient2());
                    output(builder, recipe.result());
                }),
                new Table(gui, REACTIONS, "reactantsreactions", "basic_reactorfuelrod"),
                new Table(gui, SOLIDS, "reactantsmappings.solid", "basic_reactorsolidaccessport"),
                new Table(gui, FLUIDS, "reactantsmappings.fluid", "reinforced_reactorfluidaccessport"),
                new Table(gui, VAPORIZATION, "vaporization", "reinforced_reactorfluidport_forge_passive"),
                new Table(gui, CONDENSATION, "condensation", "reinforced_turbinefluidport_forge_passive"));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        add(registration, Content.REPROCESSOR_RECIPE.get());
        add(registration, Content.FLUIDIZER_SOLID_RECIPE.get());
        add(registration, Content.FLUIDIZER_SOLID_MIX_RECIPE.get());
        add(registration, Content.FLUIDIZER_FLUID_MIX_RECIPE.get());
        addTables(registration);
    }

    private static <T extends MachineRecipe> void add(IRecipeRegistration registration, RecipeType<T> type) {
        registration.addRecipes(mezz.jei.api.recipe.RecipeType.createFromVanilla(type), net.minecraft.client.Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(type));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(mezz.jei.api.recipe.RecipeType.createFromVanilla(Content.REPROCESSOR_RECIPE.get()), Content.item("reprocessorcontroller"));
        for (RecipeType<?> type : List.of(Content.FLUIDIZER_SOLID_RECIPE.get(), Content.FLUIDIZER_SOLID_MIX_RECIPE.get(), Content.FLUIDIZER_FLUID_MIX_RECIPE.get())) {
            station(registration, type);
        }
        for (mezz.jei.api.recipe.RecipeType<?> type : List.of(REACTIONS, SOLIDS, FLUIDS)) {
            registration.addRecipeCatalysts(type, Content.item("basic_reactorcontroller"), Content.item("reinforced_reactorcontroller"));
        }
        registration.addRecipeCatalysts(VAPORIZATION, Content.item("reinforced_reactorcontroller"));
        registration.addRecipeCatalysts(CONDENSATION, Content.item("basic_turbinecontroller"), Content.item("reinforced_turbinecontroller"));
    }

    @SuppressWarnings("unchecked")
    private static <T extends MachineRecipe> void station(IRecipeCatalystRegistration registration, RecipeType<?> type) {
        registration.addRecipeCatalysts(mezz.jei.api.recipe.RecipeType.createFromVanilla((RecipeType<T>) type), Content.item("fluidizercontroller"));
    }
}
