package industrialnexus.older;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/** There are no templates yet, so nothing is ever one of these. */
public abstract class SmithingTemplateItem extends Item {
    private SmithingTemplateItem(Properties properties) { super(properties); }

    public abstract Component getBaseSlotDescription();

    public abstract Component getAdditionSlotDescription();

    public abstract List<ResourceLocation> getBaseSlotEmptyIcons();

    public abstract List<ResourceLocation> getAdditionalSlotEmptyIcons();
}
