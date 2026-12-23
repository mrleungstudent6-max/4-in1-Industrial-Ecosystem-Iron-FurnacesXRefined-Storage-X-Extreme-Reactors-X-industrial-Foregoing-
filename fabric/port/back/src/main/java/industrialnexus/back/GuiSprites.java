package industrialnexus.back;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

/** Pictures for screens that are files of their own in newer versions. The settings next to a picture say how it is made larger. */
public final class GuiSprites {
    private static final Map<ResourceLocation, Sprite> KNOWN = new HashMap<>();

    private record Border(int left, int top, int right, int bottom) {
        static Border read(JsonObject scaling) {
            if (!scaling.has("border")) return new Border(0, 0, 0, 0);
            if (!scaling.get("border").isJsonObject()) { int b = scaling.get("border").getAsInt(); return new Border(b, b, b, b); }
            JsonObject b = scaling.getAsJsonObject("border");
            return new Border(b.get("left").getAsInt(), b.get("top").getAsInt(), b.get("right").getAsInt(), b.get("bottom").getAsInt());
        }
    }

    /** A part of a texture. Without a border it is stretched, or repeated if it is a tile. */
    private record Sprite(ResourceLocation texture, int u, int v, int width, int height, int textureWidth, int textureHeight, @Nullable Border border, boolean tile) {
        void draw(GuiGraphics g, int x, int y, int w, int h, int fromU, int fromV, int fromWidth, int fromHeight) {
            if (w > 0 && h > 0 && fromWidth > 0 && fromHeight > 0) g.blit(texture, x, y, w, h, u + fromU, v + fromV, fromWidth, fromHeight, textureWidth, textureHeight);
        }

        void repeat(GuiGraphics g, int x, int y, int w, int h, int fromU, int fromV, int fromWidth, int fromHeight) {
            if (fromWidth <= 0 || fromHeight <= 0) return;
            for (int dy = 0; dy < h; dy += fromHeight) for (int dx = 0; dx < w; dx += fromWidth) {
                int pw = Math.min(fromWidth, w - dx), ph = Math.min(fromHeight, h - dy);
                draw(g, x + dx, y + dy, pw, ph, fromU, fromV, pw, ph);
            }
        }
    }

    private GuiSprites() {}

    public static void reload() { KNOWN.clear(); }

    private static Sprite find(ResourceLocation id) { return KNOWN.computeIfAbsent(id, GuiSprites::load); }

    private static Sprite load(ResourceLocation id) {
        ResourceManager resources = Minecraft.getInstance().getResourceManager();
        ResourceLocation texture = new ResourceLocation(id.getNamespace(), "textures/gui/sprites/" + id.getPath() + ".png");
        var file = resources.getResource(texture);
        if (file.isEmpty()) {
            Sprite own = vanilla(id);
            if (own != null) return own;
            Back.LOGGER.warn("There is no picture {}", id);
            return new Sprite(texture, 0, 0, 16, 16, 16, 16, null, false);
        }
        int width = 16, height = 16;
        try (var in = file.get().open(); NativeImage image = NativeImage.read(in)) {
            width = image.getWidth();
            height = image.getHeight();
        } catch (java.io.IOException e) { Back.LOGGER.warn("Cannot read {}", texture, e); }
        var meta = resources.getResource(new ResourceLocation(id.getNamespace(), texture.getPath() + ".mcmeta"));
        if (meta.isPresent()) try (var in = meta.get().openAsReader()) {
            JsonObject json = JsonParser.parseReader(in).getAsJsonObject();
            if (json.has("gui") && json.getAsJsonObject("gui").has("scaling")) {
                JsonObject scaling = json.getAsJsonObject("gui").getAsJsonObject("scaling");
                String type = scaling.get("type").getAsString();
                return new Sprite(texture, 0, 0, width, height, width, height, type.equals("nine_slice") ? Border.read(scaling) : null, type.equals("tile"));
            }
        } catch (java.io.IOException | RuntimeException e) { Back.LOGGER.warn("Cannot read the settings of {}", texture, e); }
        return new Sprite(texture, 0, 0, width, height, width, height, null, false);
    }

    /** Where this version of the game has its own pictures that the modules use. */
    private static @Nullable Sprite vanilla(ResourceLocation id) {
        if (!id.getNamespace().equals("minecraft")) return null;
        ResourceLocation widgets = new ResourceLocation("textures/gui/widgets.png");
        return switch (id.getPath()) {
            case "widget/button" -> new Sprite(widgets, 0, 66, 200, 20, 256, 256, new Border(3, 3, 3, 3), false);
            case "widget/button_highlighted" -> new Sprite(widgets, 0, 86, 200, 20, 256, 256, new Border(3, 3, 3, 3), false);
            case "widget/button_disabled" -> new Sprite(widgets, 0, 46, 200, 20, 256, 256, new Border(3, 3, 3, 3), false);
            case "container/slot" -> new Sprite(new ResourceLocation("textures/gui/container/stats_icons.png"), 0, 0, 18, 18, 128, 128, null, false);
            case "widget/checkbox" -> checkbox(0, 0);
            case "widget/checkbox_highlighted" -> checkbox(20, 0);
            case "widget/checkbox_selected" -> checkbox(0, 20);
            case "widget/checkbox_selected_highlighted" -> checkbox(20, 20);
            case "toast/tree" -> new Sprite(new ResourceLocation("textures/gui/toasts.png"), 216, 0, 20, 20, 256, 256, null, false);
            default -> null;
        };
    }

    private static Sprite checkbox(int u, int v) { return new Sprite(new ResourceLocation("textures/gui/checkbox.png"), u, v, 20, 20, 64, 64, null, false); }

    public static void draw(GuiGraphics g, ResourceLocation id, int x, int y, int width, int height) {
        Sprite s = find(id);
        if (s.border == null) {
            if (s.tile) s.repeat(g, x, y, width, height, 0, 0, s.width, s.height);
            else s.draw(g, x, y, width, height, 0, 0, s.width, s.height);
            return;
        }
        if (width == s.width && height == s.height) {
            s.draw(g, x, y, width, height, 0, 0, width, height);
            return;
        }
        Border b = s.border;
        int l = Math.min(b.left, width / 2), r = Math.min(b.right, width / 2), t = Math.min(b.top, height / 2), o = Math.min(b.bottom, height / 2);
        int w = width - l - r, h = height - t - o, fw = s.width - b.left - b.right, fh = s.height - b.top - b.bottom;
        int ru = s.width - r, ov = s.height - o;
        s.draw(g, x, y, l, t, 0, 0, l, t);
        s.repeat(g, x + l, y, w, t, b.left, 0, fw, t);
        s.draw(g, x + l + w, y, r, t, ru, 0, r, t);
        s.repeat(g, x, y + t, l, h, 0, b.top, l, fh);
        s.repeat(g, x + l, y + t, w, h, b.left, b.top, fw, fh);
        s.repeat(g, x + l + w, y + t, r, h, ru, b.top, r, fh);
        s.draw(g, x, y + t + h, l, o, 0, ov, l, o);
        s.repeat(g, x + l, y + t + h, w, o, b.left, ov, fw, o);
        s.draw(g, x + l + w, y + t + h, r, o, ru, ov, r, o);
    }

    public static void drawPart(GuiGraphics g, ResourceLocation id, int spriteWidth, int spriteHeight, int u, int v, int x, int y, int width, int height) {
        Sprite s = find(id);
        s.draw(g, x, y, width, height, u * s.width / spriteWidth, v * s.height / spriteHeight, width * s.width / spriteWidth, height * s.height / spriteHeight);
    }
}
