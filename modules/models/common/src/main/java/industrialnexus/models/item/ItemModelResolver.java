package industrialnexus.models.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Finds out what an item shows, also for items of the game and of other mods. */
public final class ItemModelResolver {
    public static final ItemModelResolver INSTANCE = new ItemModelResolver();

    private ItemModelResolver() {}

    public void updateForLiving(ItemStackRenderState output, ItemStack stack, ItemDisplayContext context, boolean left, LivingEntity owner) {
        updateForTopItem(output, stack, context, left, owner.level(), owner, owner.getId() + context.ordinal());
    }

    public void updateForTopItem(ItemStackRenderState output, ItemStack stack, ItemDisplayContext context, boolean left, @Nullable Level level, @Nullable LivingEntity owner, int seed) {
        output.clear();
        if (stack.isEmpty()) return;
        output.context = context;
        output.left = left;
        appendItemLayers(output, stack, context, level, owner, seed);
    }

    public void appendItemLayers(ItemStackRenderState output, ItemStack stack, ItemDisplayContext context, @Nullable Level level, @Nullable LivingEntity owner, int seed) {
        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(stack, level, owner, seed);
        if (model instanceof StackModel own) {
            if (stack.hasFoil()) output.foil = true;
            own.model().update(output, stack, this, context, level instanceof ClientLevel client ? client : null, owner, seed);
        } else {
            output.newLayer().setWhole(stack, model);
        }
    }
}
