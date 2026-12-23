package industrialnexus.back;

import net.minecraft.advancements.Advancement;
import net.minecraft.resources.ResourceLocation;

public record AdvancementHolder(ResourceLocation id, Advancement value) {}
