package industrialnexus.neo.forge.client;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.color.item.ItemColors;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

/** The bundled mods are set up before the game has a place for their colours, so they are kept until it has. */
public final class Colors {
    private static final List<Consumer<BlockColors>> BLOCKS = new ArrayList<>();
    private static final List<Consumer<ItemColors>> ITEMS = new ArrayList<>();

    private Colors() {}

    public static void block(BlockColor color, Block... blocks) { BLOCKS.add(colors -> colors.register(color, blocks)); }

    public static void item(ItemColor color, ItemLike... items) { ITEMS.add(colors -> colors.register(color, items)); }

    static void apply(BlockColors colors) { BLOCKS.forEach(c -> c.accept(colors)); }

    static void apply(ItemColors colors) { ITEMS.forEach(c -> c.accept(colors)); }
}
