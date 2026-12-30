package industrialnexus.extremereactors.jei;

import industrialnexus.extremereactors.Content;
import industrialnexus.extremereactors.ExtremeReactors;
import industrialnexus.extremereactors.recipe.FluidizerRecipe;
import industrialnexus.extremereactors.recipe.MachineRecipe;
import industrialnexus.extremereactors.recipe.ReprocessorRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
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

/**
 * Shows the recipes of the reprocessor and the fluidizer in JEI.
 * Only uses what JEI 10.2 has too: that is the newest one for 1.18.2 on Modrinth.
 */
@mezz.jei.api.JeiPlugin
public final class JeiPlugin implements IModPlugin {
    /** How much of a fluid JEI calls a millibucket on this mod loader. */
    private static final long FLUID = net.neoforged.fml.ModList.get().isLoaded("fabricloader") ? 81 : 1;

    private static IGuiHelper gui;

    /** What the pages have in common. */
    private abstract static class Page<T> implements IRecipeCategory<T> {
        private final mezz.jei.api.recipe.RecipeType<T> type;
        private final Component title;
        private final IDrawable icon, background, arrow;

        Page(mezz.jei.api.recipe.RecipeType<T> type, Component title, String icon, int width, int height) {
            this.type = type;
            this.title = title;
            this.icon = gui.createDrawableItemStack(new ItemStack(Content.item(icon)));
            this.background = gui.createBlankDrawable(width, height);
            this.arrow = gui.createDrawable(FURNACE, 79, 34, 24, 17);
        }

        @Override
        public mezz.jei.api.recipe.RecipeType<T> getRecipeType() {
            return type;
        }

        /** Asked for by JEI 10.2 only. */
        public ResourceLocation getUid() {
            return type.getUid();
        }

        /** Asked for by JEI 10.2 only. */
        public Class<? extends T> getRecipeClass() {
            return type.getRecipeClass();
        }

        @Override
        public Component getTitle() {
            return title;
        }

        @Override
        public IDrawable getBackground() {
            return background;
        }

        @Override
        public IDrawable getIcon() {
            return icon;
        }

        void drawArrow(GuiGraphics graphics, int x, int y) {
            arrow.draw(graphics, x, y);
        }
    }

    private static final ResourceLocation FURNACE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/furnace.png");

    private static IRecipeSlotBuilder slot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y) {
        return builder.addSlot(role, x, y).setBackground(gui.getSlotDrawable(), -1, -1);
    }

    private static void fluid(IIngredientAcceptor<?> slot, Fluid fluid, long amount) {
        slot.addFluidStack(fluid, amount);
    }

    private interface Layout<T> {
        void slots(IRecipeLayoutBuilder builder, T recipe);
    }

    private static final class Category<T extends MachineRecipe> extends Page<RecipeHolder<T>> {
        private final Layout<T> layout;
        private final java.util.function.ToIntFunction<T> ticks;
        private final java.util.Map<Integer, IDrawable> arrows = new java.util.HashMap<>();

        Category(RecipeType<T> type, String machine, String title, java.util.function.ToIntFunction<T> ticks, Layout<T> layout) {
            super(mezz.jei.api.recipe.RecipeType.createFromVanilla(type), Component.translatable("compat.bigreactors.jei." + machine + ".recipecategory." + title),
                    machine + "controller", 120, 34);
            this.layout = layout;
            this.ticks = ticks;
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<T> recipe, IFocusGroup focuses) {
            layout.slots(builder, recipe.value());
        }

        @Override
        public void draw(RecipeHolder<T> recipe, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            drawArrow(graphics, 56, 9);
            arrows.computeIfAbsent(ticks.applyAsInt(recipe.value()), time -> gui.drawableBuilder(FURNACE, 176, 14, 24, 17)
                    .buildAnimated(time, IDrawableAnimated.StartDirection.LEFT, false)).draw(graphics, 56, 9);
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

    private static final class Table extends Page<Entry> {
        Table(mezz.jei.api.recipe.RecipeType<Entry> type, String title, String icon) {
            super(type, Component.translatable("compat.bigreactors.jei." + title + ".recipecategory.title"),
                    icon, 150, type == REACTIONS ? 64 : 42);
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Entry entry, IFocusGroup focuses) {
            fill(slot(builder, RecipeIngredientRole.INPUT, 37, 5), entry.input);
            fill(slot(builder, RecipeIngredientRole.OUTPUT, 97, 5), entry.output);
        }

        private static void fill(IRecipeSlotBuilder slot, Object content) {
            if (content instanceof Reactant reactant) {
                slot.addIngredient(ReactantType.INSTANCE, reactant);
            } else {
                for (Object one : (List<?>) content) {
                    if (one instanceof Fluid fluid) {
                        fluid(slot.setFluidRenderer(FLUID * 1000, false, 16, 16), fluid, FLUID * 1000);
                    } else {
                        slot.addItemStack(new ItemStack((Item) one));
                    }
                }
            }
        }

        @Override
        public void draw(Entry entry, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            drawArrow(graphics, 63, 5);
            Font font = Minecraft.getInstance().font;
            int y = 28;
            for (Component note : entry.notes) {
                String text = note.getString();
                graphics.drawString(font, text, (150 - font.width(text)) / 2, y, 0xff404040, false);
                y += font.lineHeight + 2;
            }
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
        slot(builder, RecipeIngredientRole.INPUT, x, 9).addItemStacks(List.of(ingredient.getItems()));
    }

    private static void input(IRecipeLayoutBuilder builder, int x, SizedFluidIngredient ingredient) {
        IRecipeSlotBuilder slot = slot(builder, RecipeIngredientRole.INPUT, x, 9).setFluidRenderer(FLUID * ingredient.amount(), false, 16, 16);
        for (FluidStack fluid : ingredient.getFluids()) {
            fluid(slot, fluid.getFluid(), FLUID * ingredient.amount());
        }
    }

    private static void output(IRecipeLayoutBuilder builder, FluidStack result) {
        fluid(slot(builder, RecipeIngredientRole.OUTPUT, 96, 9).setFluidRenderer(FLUID * result.getAmount(), false, 16, 16), result.getFluid(), FLUID * result.getAmount());
    }

    @Override
    public ResourceLocation getPluginUid() {
        return ExtremeReactors.id("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
                new Category<>(Content.REPROCESSOR_RECIPE.get(), "reprocessor", "title", r -> ReprocessorRecipe.TICKS, (builder, recipe) -> {
                    input(builder, 6, recipe.waste());
                    input(builder, 28, recipe.fluid());
                    slot(builder, RecipeIngredientRole.OUTPUT, 96, 9).addItemStack(recipe.result().copy());
                }),
                new Category<>(Content.FLUIDIZER_SOLID_RECIPE.get(), "fluidizer", "solid.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 28, recipe.ingredient());
                    output(builder, recipe.result());
                }),
                new Category<>(Content.FLUIDIZER_SOLID_MIX_RECIPE.get(), "fluidizer", "solidmixing.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 6, recipe.ingredient1());
                    input(builder, 28, recipe.ingredient2());
                    output(builder, recipe.result());
                }),
                new Category<>(Content.FLUIDIZER_FLUID_MIX_RECIPE.get(), "fluidizer", "fluidmixing.title", FluidizerRecipe::ticks, (builder, recipe) -> {
                    input(builder, 6, recipe.ingredient1());
                    input(builder, 28, recipe.ingredient2());
                    output(builder, recipe.result());
                }),
                new Table(REACTIONS, "reactantsreactions", "basic_reactorfuelrod"),
                new Table(SOLIDS, "reactantsmappings.solid", "basic_reactorsolidaccessport"),
                new Table(FLUIDS, "reactantsmappings.fluid", "reinforced_reactorfluidaccessport"),
                new Table(VAPORIZATION, "vaporization", "reinforced_reactorfluidport_forge_passive"),
                new Table(CONDENSATION, "condensation", "reinforced_turbinefluidport_forge_passive"));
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
        station(registration, "reprocessorcontroller", mezz.jei.api.recipe.RecipeType.createFromVanilla(Content.REPROCESSOR_RECIPE.get()));
        station(registration, "fluidizercontroller", mezz.jei.api.recipe.RecipeType.createFromVanilla(Content.FLUIDIZER_SOLID_RECIPE.get()),
                mezz.jei.api.recipe.RecipeType.createFromVanilla(Content.FLUIDIZER_SOLID_MIX_RECIPE.get()),
                mezz.jei.api.recipe.RecipeType.createFromVanilla(Content.FLUIDIZER_FLUID_MIX_RECIPE.get()));
        station(registration, "basic_reactorcontroller", REACTIONS, SOLIDS, FLUIDS);
        station(registration, "reinforced_reactorcontroller", REACTIONS, SOLIDS, FLUIDS, VAPORIZATION);
        station(registration, "basic_turbinecontroller", CONDENSATION);
        station(registration, "reinforced_turbinecontroller", CONDENSATION);
    }

    private static void station(IRecipeCatalystRegistration registration, String block, mezz.jei.api.recipe.RecipeType<?>... types) {
        registration.addRecipeCatalyst(new ItemStack(Content.item(block)), types);
    }
}
