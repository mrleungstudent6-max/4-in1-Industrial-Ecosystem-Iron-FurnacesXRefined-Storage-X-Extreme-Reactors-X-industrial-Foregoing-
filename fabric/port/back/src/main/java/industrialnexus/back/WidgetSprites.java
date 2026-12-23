package industrialnexus.back;

import net.minecraft.resources.ResourceLocation;

public record WidgetSprites(ResourceLocation enabled, ResourceLocation disabled, ResourceLocation enabledFocused, ResourceLocation disabledFocused) {
    public WidgetSprites(ResourceLocation normal, ResourceLocation focused) { this(normal, normal, focused, focused); }

    public WidgetSprites(ResourceLocation enabled, ResourceLocation disabled, ResourceLocation focused) { this(enabled, disabled, focused, disabled); }

    public ResourceLocation get(boolean isEnabled, boolean isFocused) { return isEnabled ? isFocused ? enabledFocused : enabled : isFocused ? disabledFocused : disabled; }
}
