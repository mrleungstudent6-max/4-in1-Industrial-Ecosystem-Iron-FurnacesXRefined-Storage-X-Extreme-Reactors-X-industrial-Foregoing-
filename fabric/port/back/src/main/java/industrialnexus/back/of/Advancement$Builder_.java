package industrialnexus.back.of;

import industrialnexus.back.AdvancementHolder;
import industrialnexus.back.AdvancementRequirements$Strategy;
import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;

public final class Advancement$Builder_ {
    private Advancement$Builder_() {}

    public static AdvancementHolder build(Advancement.Builder builder, ResourceLocation id) { return new AdvancementHolder(id, builder.build(id)); }

    public static Advancement.Builder requirements(Advancement.Builder builder, AdvancementRequirements$Strategy strategy) { return builder; }
}
