package industrialnexus.back;

import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;

/** Recipes look into containers here. */
public final class Inputs {
    private Inputs() {}

    /** Something that only shows an input. */
    private static final class Shown extends SimpleContainer {
        private final RecipeInput input;

        private Shown(RecipeInput input) {
            super(input.size());
            this.input = input;
            for (int i = 0; i < input.size(); i++) setItem(i, input.getItem(i));
        }
    }

    private record Grid(CraftingInput input) implements CraftingContainer {
        @Override
        public int getWidth() { return input.width(); }

        @Override
        public int getHeight() { return input.height(); }

        @Override
        public List<ItemStack> getItems() { return List.copyOf(input.items()); }

        @Override
        public int getContainerSize() { return input.size(); }

        @Override
        public boolean isEmpty() { return input.isEmpty(); }

        @Override
        public ItemStack getItem(int slot) { return slot < 0 || slot >= input.size() ? ItemStack.EMPTY : input.getItem(slot); }

        @Override
        public ItemStack removeItem(int slot, int amount) { return ItemStack.EMPTY; }

        @Override
        public ItemStack removeItemNoUpdate(int slot) { return ItemStack.EMPTY; }

        @Override
        public void setItem(int slot, ItemStack stack) {}

        @Override
        public void setChanged() {}

        @Override
        public boolean stillValid(Player player) { return true; }

        @Override
        public void clearContent() {}

        @Override
        public void fillStackedContents(StackedContents contents) { input.items().forEach(contents::accountSimpleStack); }
    }

    public static Container container(RecipeInput input) { return input instanceof CraftingInput c ? new Grid(c) : new Shown(input); }

    public static RecipeInput input(Container container) {
        if (container instanceof Shown shown) return shown.input;
        if (container instanceof CraftingContainer c) return crafting(c);
        return new RecipeInput() {
            @Override
            public ItemStack getItem(int slot) { return container.getItem(slot); }

            @Override
            public int size() { return container.getContainerSize(); }
        };
    }

    public static CraftingInput crafting(CraftingContainer c) { return c instanceof Grid grid ? grid.input : CraftingInput.of(c.getWidth(), c.getHeight(), c.getItems()); }
}
