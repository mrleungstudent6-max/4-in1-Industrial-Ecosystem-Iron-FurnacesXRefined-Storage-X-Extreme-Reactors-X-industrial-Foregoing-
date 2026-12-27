package industrialnexus.older;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Matrix4f;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** Newer versions draw screens through one object. Here it only knows the pose, and everything is drawn at once. */
public final class GuiGraphics {
    private final Minecraft game = Minecraft.getInstance();
    private final PoseStack pose;

    public GuiGraphics(PoseStack pose) { this.pose = pose; }

    public PoseStack pose() { return pose; }

    public void setColor(float red, float green, float blue, float alpha) { RenderSystem.setShaderColor(red, green, blue, alpha); }

    public void flush() {}

    // ------------------------------------------------------------------ parts of the screen

    private static final java.util.ArrayDeque<int[]> SCISSORS = new java.util.ArrayDeque<>();

    /** Each one is only within the one around it. */
    public void enableScissor(int left, int top, int right, int bottom) {
        int[] outer = SCISSORS.peek();
        if (outer != null) {
            left = Math.max(left, outer[0]);
            top = Math.max(top, outer[1]);
            right = Math.max(left, Math.min(right, outer[2]));
            bottom = Math.max(top, Math.min(bottom, outer[3]));
        }
        SCISSORS.push(new int[] {left, top, right, bottom});
        scissor(left, top, right, bottom);
    }

    /** The game has its own method for this only from 1.19.1 on. */
    private static void scissor(int left, int top, int right, int bottom) {
        var window = Minecraft.getInstance().getWindow();
        double scale = window.getGuiScale();
        RenderSystem.enableScissor((int) (left * scale), (int) (window.getHeight() - bottom * scale),
                Math.max(0, (int) ((right - left) * scale)), Math.max(0, (int) ((bottom - top) * scale)));
    }

    public void disableScissor() {
        SCISSORS.poll();
        int[] outer = SCISSORS.peek();
        if (outer == null) RenderSystem.disableScissor();
        else scissor(outer[0], outer[1], outer[2], outer[3]);
    }

    // ------------------------------------------------------------------ colours

    public void fill(int left, int top, int right, int bottom, int color) { GuiComponent.fill(pose, left, top, right, bottom, color); }

    public void fill(int left, int top, int right, int bottom, int z, int color) {
        pose.pushPose();
        pose.translate(0, 0, z);
        fill(left, top, right, bottom, color);
        pose.popPose();
    }

    public void fill(RenderType type, int left, int top, int right, int bottom, int color) { fill(type, left, top, right, bottom, 0, color); }

    /** The kinds that lie over everything do not look at the depth. */
    public void fill(RenderType type, int left, int top, int right, int bottom, int z, int color) {
        boolean over = type == GuiTypes.OVERLAY;
        if (over) RenderSystem.disableDepthTest();
        else RenderSystem.enableDepthTest();
        fill(left, top, right, bottom, z, color);
        if (over) RenderSystem.enableDepthTest();
    }

    public void hLine(int from, int to, int y, int color) { fill(Math.min(from, to), y, Math.max(from, to) + 1, y + 1, color); }

    public void vLine(int x, int from, int to, int color) { fill(x, Math.min(from, to) + 1, x + 1, Math.max(from, to), color); }

    public void fillGradient(int left, int top, int right, int bottom, int from, int to) { gradient(left, top, right, bottom, 0, from, to); }

    private void gradient(int left, int top, int right, int bottom, int z, int from, int to) {
        RenderSystem.disableTexture();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f at = pose.last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        corner(buffer, at, left, top, z, from);
        corner(buffer, at, left, bottom, z, to);
        corner(buffer, at, right, bottom, z, to);
        corner(buffer, at, right, top, z, from);
        Tesselator.getInstance().end();
        RenderSystem.disableBlend();
        RenderSystem.enableTexture();
    }

    private static void corner(BufferBuilder buffer, Matrix4f at, int x, int y, int z, int color) {
        buffer.vertex(at, x, y, z).color(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24).endVertex();
    }

    // ------------------------------------------------------------------ pictures

    private void quad(ResourceLocation texture, float left, float right, float top, float bottom, float z, float u0, float u1, float v0, float v1) {
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        Matrix4f at = pose.last().pose();
        BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        buffer.vertex(at, left, bottom, z).uv(u0, v1).endVertex();
        buffer.vertex(at, right, bottom, z).uv(u1, v1).endVertex();
        buffer.vertex(at, right, top, z).uv(u1, v0).endVertex();
        buffer.vertex(at, left, top, z).uv(u0, v0).endVertex();
        Tesselator.getInstance().end();
    }

    private void part(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int partWidth, int partHeight, int textureWidth, int textureHeight) {
        quad(texture, x, x + width, y, y + height, 0, u / textureWidth, (u + partWidth) / textureWidth, v / textureHeight, (v + partHeight) / textureHeight);
    }

    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height) { part(texture, x, y, width, height, u, v, width, height, 256, 256); }

    public void blit(ResourceLocation texture, int x, int y, float u, float v, int width, int height, int textureWidth, int textureHeight) { part(texture, x, y, width, height, u, v, width, height, textureWidth, textureHeight); }

    public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int partWidth, int partHeight, int textureWidth, int textureHeight) { part(texture, x, y, width, height, u, v, partWidth, partHeight, textureWidth, textureHeight); }

    public void blit(int x, int y, int z, int width, int height, TextureAtlasSprite sprite) {
        quad(sprite.atlas().location(), x, x + width, y, y + height, z, sprite.getU0(), sprite.getU1(), sprite.getV0(), sprite.getV1());
    }

    public void blit(int x, int y, int z, int width, int height, TextureAtlasSprite sprite, float red, float green, float blue, float alpha) {
        float[] was = RenderSystem.getShaderColor().clone();
        RenderSystem.setShaderColor(red, green, blue, alpha);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        blit(x, y, z, width, height, sprite);
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(was[0], was[1], was[2], was[3]);
    }

    public int guiWidth() { return Minecraft.getInstance().getWindow().getGuiScaledWidth(); }

    public int guiHeight() { return Minecraft.getInstance().getWindow().getGuiScaledHeight(); }

    // ------------------------------------------------------------------ text

    public int drawString(Font font, String text, int x, int y, int color) { return drawString(font, text, x, y, color, true); }

    public int drawString(Font font, @Nullable String text, int x, int y, int color, boolean shadow) {
        if (text == null) return 0;
        return shadow ? font.drawShadow(pose, text, x, y, color) : font.draw(pose, text, x, y, color);
    }

    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color) { return drawString(font, text, x, y, color, true); }

    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) { return shadow ? font.drawShadow(pose, text, x, y, color) : font.draw(pose, text, x, y, color); }

    public int drawString(Font font, Component text, int x, int y, int color) { return drawString(font, text, x, y, color, true); }

    public int drawString(Font font, Component text, int x, int y, int color, boolean shadow) { return drawString(font, text.getVisualOrderText(), x, y, color, shadow); }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        FormattedCharSequence line = text.getVisualOrderText();
        drawString(font, line, x - font.width(line) / 2, y, color);
    }

    // ------------------------------------------------------------------ items

    /** Items are drawn without a pose here, so it goes to where that of the whole screen is. */
    private void item(float z, Consumer<ItemRenderer> draw) {
        ItemRenderer renderer = game.getItemRenderer();
        PoseStack view = RenderSystem.getModelViewStack();
        float was = renderer.blitOffset;
        view.pushPose();
        view.mulPoseMatrix(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        renderer.blitOffset = z;
        try { draw.accept(renderer); } finally {
            renderer.blitOffset = was;
            view.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    public void renderItem(ItemStack stack, int x, int y) { renderItem(game.player, game.level, stack, x, y, 0, 0); }

    public void renderItem(@Nullable LivingEntity holder, @Nullable Level level, ItemStack stack, int x, int y, int seed, int z) {
        // The item itself stands 100 before this and 150 in newer versions.
        if (!stack.isEmpty()) item(50 + z, renderer -> { if (holder == null) renderer.renderAndDecorateFakeItem(stack, x, y); else renderer.renderAndDecorateItem(holder, stack, x, y, seed); });
    }

    public void renderFakeItem(ItemStack stack, int x, int y) { if (!stack.isEmpty()) item(50, renderer -> renderer.renderAndDecorateFakeItem(stack, x, y)); }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y) { renderItemDecorations(font, stack, x, y, null); }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y, @Nullable String count) { if (!stack.isEmpty()) item(0, renderer -> renderer.renderGuiItemDecorations(font, stack, x, y, count)); }

    // ------------------------------------------------------------------ tooltips

    public void renderTooltip(Font font, ItemStack stack, int x, int y) { renderTooltip(font, lines(stack), stack.getTooltipImage(), x, y); }

    private List<Component> lines(ItemStack stack) { return stack.getTooltipLines(game.player, game.options.advancedItemTooltips ? TooltipFlag.Default.ADVANCED : TooltipFlag.Default.NORMAL); }

    public void renderTooltip(Font font, List<Component> lines, Optional<TooltipComponent> image, int x, int y) {
        List<ClientTooltipComponent> parts = new ArrayList<>();
        for (Component line : lines) parts.add(ClientTooltipComponent.create(line.getVisualOrderText()));
        image.ifPresent(what -> parts.add(Math.min(1, parts.size()), TooltipParts.of(what)));
        renderTooltipInternal(font, parts, x, y, DefaultTooltipPositioner.INSTANCE);
    }

    public void renderTooltip(Font font, Component line, int x, int y) { renderTooltip(font, List.of(line.getVisualOrderText()), x, y); }

    public void renderComponentTooltip(Font font, List<Component> lines, int x, int y) { renderTooltip(font, lines.stream().map(Component::getVisualOrderText).toList(), x, y); }

    public void renderTooltip(Font font, List<? extends FormattedCharSequence> lines, int x, int y) {
        List<ClientTooltipComponent> parts = new ArrayList<>();
        for (FormattedCharSequence line : lines) parts.add(ClientTooltipComponent.create(line));
        renderTooltipInternal(font, parts, x, y, DefaultTooltipPositioner.INSTANCE);
    }

    public void renderTooltipInternal(Font font, List<ClientTooltipComponent> parts, int x, int y, ClientTooltipPositioner positioner) {
        if (parts.isEmpty()) return;
        int width = 0, height = parts.size() == 1 ? -2 : 0;
        for (ClientTooltipComponent part : parts) {
            width = Math.max(width, part.getWidth(font));
            height += part.getHeight();
        }
        Vector2i at = positioner.positionTooltip(game.getWindow().getGuiScaledWidth(), game.getWindow().getGuiScaledHeight(), x, y, width, height);
        int left = at.x, top = at.y;
        pose.pushPose();
        pose.translate(0, 0, 400);
        RenderSystem.enableDepthTest();
        frame(left - 3, top - 3, left + width + 3, top + height + 3);
        int line = top;
        MultiBufferSource.BufferSource buffers = MultiBufferSource.immediate(Tesselator.getInstance().getBuilder());
        for (int i = 0; i < parts.size(); i++) {
            parts.get(i).renderText(font, left, line, pose.last().pose(), buffers);
            line += parts.get(i).getHeight() + (i == 0 ? 2 : 0);
        }
        buffers.endBatch();
        line = top;
        for (int i = 0; i < parts.size(); i++) {
            ClientTooltipComponent part = parts.get(i);
            if (part instanceof Ported) part.renderImage(font, left, line, pose, game.getItemRenderer(), 0);
            else picture(font, part, left, line);
            line += part.getHeight() + (i == 0 ? 2 : 0);
        }
        pose.popPose();
    }

    /** Those of the game draw items in front of the number that they get. */
    private void picture(Font font, ClientTooltipComponent part, int x, int y) {
        PoseStack flat = new PoseStack();
        PoseStack view = RenderSystem.getModelViewStack();
        view.pushPose();
        view.mulPoseMatrix(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        try { part.renderImage(font, x, y, flat, game.getItemRenderer(), 0); } finally {
            view.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    /** The box behind a tooltip, in the colours that players know. */
    private void frame(int left, int top, int right, int bottom) {
        int back = 0xF0100010, light = 0x505000FF, dark = 0x5028007F;
        gradient(left, top - 1, right, top, 0, back, back);
        gradient(left, bottom, right, bottom + 1, 0, back, back);
        gradient(left, top, right, bottom, 0, back, back);
        gradient(left - 1, top, left, bottom, 0, back, back);
        gradient(right, top, right + 1, bottom, 0, back, back);
        gradient(left, top + 1, left + 1, bottom - 1, 0, light, dark);
        gradient(right - 1, top + 1, right, bottom - 1, 0, light, dark);
        gradient(left, top, right, top + 1, 0, light, light);
        gradient(left, bottom - 1, right, bottom, 0, dark, dark);
    }
}
