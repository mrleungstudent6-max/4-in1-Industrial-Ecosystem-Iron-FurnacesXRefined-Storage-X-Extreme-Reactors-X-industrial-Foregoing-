// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.util;

import com.refinedmods.refinedstorage.api.autocrafting.preview.Preview;
import com.refinedmods.refinedstorage.api.autocrafting.preview.TreePreview;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey;
import com.refinedmods.refinedstorage.common.autocrafting.TaskCompletedToast;
import com.refinedmods.refinedstorage.common.autocrafting.preview.AutocraftingPreviewScreen;
import com.refinedmods.refinedstorage.common.autocrafting.preview.AutocraftingRequest;
import com.refinedmods.refinedstorage.common.support.direction.OrientedDirection;

import java.util.List;
import java.util.UUID;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class ClientPlatformUtil {
    private static final SystemToast.SystemToastId MESSAGE_TOAST_ID = new SystemToast.SystemToastId();
    private static final ResourceLocation SLOT_HIGHLIGHT_BACK_SPRITE = ResourceLocation.withDefaultNamespace(
        "container/slot_highlight_back");
    private static final ResourceLocation SLOT_HIGHLIGHT_FRONT_SPRITE = ResourceLocation.withDefaultNamespace(
        "container/slot_highlight_front");

    private ClientPlatformUtil() {
    }

    @Nullable
    public static Level getClientLevel() { // avoids classloading issues
        return Minecraft.getInstance().level;
    }

    public static void addMessageToast(final Component title, final Component message) {
        final Minecraft minecraft = Minecraft.getInstance();
        final SystemToast toast = SystemToast.multiline(minecraft, MESSAGE_TOAST_ID, title, message);
        minecraft.getToastManager().addToast(toast);
    }

    public static void autocraftingPreviewResponseReceived(final UUID id, final Preview preview) {
        if (Minecraft.getInstance().screen instanceof AutocraftingPreviewScreen screen) {
            screen.getMenu().previewResponseReceived(id, preview);
        }
    }

    public static void autocraftingPreviewResponseReceived(final UUID id, final TreePreview preview) {
        if (Minecraft.getInstance().screen instanceof AutocraftingPreviewScreen screen) {
            screen.getMenu().previewResponseReceived(id, preview);
        }
    }

    public static void autocraftingPreviewCancelResponseReceived() {
        if (Minecraft.getInstance().screen instanceof AutocraftingPreviewScreen screen) {
            screen.cancelResponseReceived();
        }
    }

    public static void autocraftingResponseReceived(final UUID id, final boolean success) {
        if (Minecraft.getInstance().screen instanceof AutocraftingPreviewScreen screen) {
            screen.getMenu().responseReceived(id, success);
        }
    }

    public static void autocraftingPreviewMaxAmountResponseReceived(final long maxAmount) {
        if (Minecraft.getInstance().screen instanceof AutocraftingPreviewScreen screen) {
            screen.getMenu().maxAmountResponseReceived(maxAmount);
        }
    }

    public static void openCraftingPreview(final List<ResourceAmount> requests, @Nullable final Object parentScreen) {
        final Minecraft minecraft = Minecraft.getInstance();
        if ((!(parentScreen instanceof Screen) && minecraft.screen == null) || minecraft.player == null) {
            return;
        }
        final Inventory inventory = minecraft.player.getInventory();
        minecraft.setScreen(new AutocraftingPreviewScreen(
            parentScreen instanceof Screen castedParentScreen ? castedParentScreen : minecraft.screen,
            inventory,
            requests.stream().map(AutocraftingRequest::of).toList()
        ));
    }

    public static void autocraftingTaskCompleted(final PlatformResourceKey resource, final long amount) {
        Minecraft.getInstance().getToastManager().addToast(new TaskCompletedToast(resource, amount));
    }

    public static void renderSlotHighlightBack(final GuiGraphics graphics, final int x, final int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_BACK_SPRITE, x - 4, y - 4, 24, 24);
    }

    public static void renderSlotHighlightFront(final GuiGraphics graphics, final int x, final int y) {
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, SLOT_HIGHLIGHT_FRONT_SPRITE, x - 4, y - 4, 24, 24);
    }

    public static void renderButtonBackground(final GuiGraphics graphics, final AbstractWidget button) {
        final String name = !button.active ? "widget/button_disabled"
            : button.isHoveredOrFocused() ? "widget/button_highlighted" : "widget/button";
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, ResourceLocation.withDefaultNamespace(name),
            button.getX(), button.getY(), button.getWidth(), button.getHeight());
    }

    public static BlockModelRotation getRotation(final OrientedDirection direction) {
        return switch (direction) {
            case NORTH -> BlockModelRotation.X0_Y0;
            case EAST -> BlockModelRotation.X0_Y90;
            case SOUTH -> BlockModelRotation.X0_Y180;
            case WEST -> BlockModelRotation.X0_Y270;
            case UP_NORTH -> BlockModelRotation.X270_Y180;
            case UP_EAST -> BlockModelRotation.X270_Y270;
            case UP_SOUTH -> BlockModelRotation.X270_Y0;
            case UP_WEST -> BlockModelRotation.X270_Y90;
            case DOWN_NORTH -> BlockModelRotation.X90_Y0;
            case DOWN_EAST -> BlockModelRotation.X90_Y90;
            case DOWN_SOUTH -> BlockModelRotation.X90_Y180;
            case DOWN_WEST -> BlockModelRotation.X90_Y270;
        };
    }

    @Nullable
    public static Player getClientPlayer() {
        return Minecraft.getInstance().player;
    }

    public static boolean isCommand() {
        return Util.getPlatform() == Util.OS.OSX;
    }

    public static boolean isCommandOrControlDown() {
        if (isCommand()) {
            final Window window = Minecraft.getInstance().getWindow();
            return InputConstants.isKeyDown(window.getWindow(), GLFW.GLFW_KEY_LEFT_SUPER)
                || InputConstants.isKeyDown(window.getWindow(), GLFW.GLFW_KEY_RIGHT_SUPER);
        }
        return net.minecraft.client.gui.screens.Screen.hasControlDown();
    }
}
