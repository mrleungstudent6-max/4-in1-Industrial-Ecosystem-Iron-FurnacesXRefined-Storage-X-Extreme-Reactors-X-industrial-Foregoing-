package industrialnexus.back;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** The used part of a crafting grid. */
public final class CraftingInput implements RecipeInput {
    public static final CraftingInput EMPTY = new CraftingInput(0, 0, List.of());
    private final int width, height;
    private final List<ItemStack> items;

    private CraftingInput(int width, int height, List<ItemStack> items) {
        this.width = width;
        this.height = height;
        this.items = items;
    }

    public static CraftingInput of(int width, int height, List<ItemStack> items) { return ofPositioned(width, height, items).input(); }

    /** Leaves out the empty rows and columns around the items. */
    public static CraftingInput$Positioned ofPositioned(int width, int height, List<ItemStack> items) {
        int left = width, right = -1, top = height, bottom = -1;
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) if (!items.get(y * width + x).isEmpty()) {
            left = Math.min(left, x);
            right = Math.max(right, x);
            top = Math.min(top, y);
            bottom = y;
        }
        if (right < 0) return new CraftingInput$Positioned(EMPTY, 0, 0);
        int w = right - left + 1, h = bottom - top + 1;
        if (w == width && h == height) return new CraftingInput$Positioned(new CraftingInput(w, h, items), 0, 0);
        List<ItemStack> used = new ArrayList<>(w * h);
        for (int y = top; y <= bottom; y++) used.addAll(items.subList(y * width + left, y * width + right + 1));
        return new CraftingInput$Positioned(new CraftingInput(w, h, used), left, top);
    }

    public int width() { return width; }

    public int height() { return height; }

    public List<ItemStack> items() { return items; }

    @Override
    public ItemStack getItem(int slot) { return items.get(slot); }

    @Override
    public int size() { return items.size(); }
}
