package industrialnexus.older.of;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.material.MaterialColor;
import net.minecraft.world.level.material.PushReaction;

/** What a block is made of is one thing here, and not a property for each of its sides. */
public final class BlockBehaviour$Properties_ {
    private static final Material USUAL = new Material(MaterialColor.NONE, false, true, true, true, false, false, PushReaction.NORMAL);

    private BlockBehaviour$Properties_() {}

    public static BlockBehaviour.Properties of() { return BlockBehaviour.Properties.of(USUAL); }

    public static BlockBehaviour.Properties mapColor(BlockBehaviour.Properties p, MaterialColor color) { return p.color(color); }

    public static BlockBehaviour.Properties liquid(BlockBehaviour.Properties p) {
        Material m = p.material;
        p.material = new Material(m.getColor(), true, false, false, false, m.isFlammable(), m.isReplaceable(), m.getPushReaction());
        return p;
    }

    public static BlockBehaviour.Properties replaceable(BlockBehaviour.Properties p) {
        Material m = p.material;
        p.material = new Material(m.getColor(), m.isLiquid(), m.isSolid(), m.blocksMotion(), m.isSolidBlocking(), m.isFlammable(), true, m.getPushReaction());
        return p;
    }

    public static BlockBehaviour.Properties pushReaction(BlockBehaviour.Properties p, PushReaction push) {
        Material m = p.material;
        p.material = new Material(m.getColor(), m.isLiquid(), m.isSolid(), m.blocksMotion(), m.isSolidBlocking(), m.isFlammable(), m.isReplaceable(), push);
        return p;
    }
}
