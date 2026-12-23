package industrialnexus.back.of;

import industrialnexus.back.GuiSprites;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class GuiGraphics_ {
    private GuiGraphics_() {}

    public static void blitSprite(GuiGraphics graphics, ResourceLocation id, int x, int y, int width, int height) { GuiSprites.draw(graphics, id, x, y, width, height); }

    public static void blitSprite(GuiGraphics graphics, ResourceLocation id, int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) { GuiSprites.drawPart(graphics, id, spriteWidth, spriteHeight, u, v, x, y, width, height); }
}
