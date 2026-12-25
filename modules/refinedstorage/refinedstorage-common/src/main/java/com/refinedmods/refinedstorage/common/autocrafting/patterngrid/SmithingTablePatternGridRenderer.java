// Modified for Industrial Nexus (2026-12): changed for Minecraft 1.21.11.
package com.refinedmods.refinedstorage.common.autocrafting.patterngrid;

import net.minecraft.client.renderer.RenderType;
import com.refinedmods.refinedstorage.common.util.ClientPlatformUtil;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SmithingTemplateItem;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import static com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridScreen.INSET_HEIGHT;
import static com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridScreen.INSET_PADDING;
import static com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridScreen.INSET_WIDTH;
import static com.refinedmods.refinedstorage.common.util.IdentifierUtil.createIdentifier;

class SmithingTablePatternGridRenderer implements PatternGridRenderer {
    private static final ResourceLocation EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM =
        ResourceLocation.withDefaultNamespace("container/slot/smithing_template_armor_trim");
    private static final ResourceLocation EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE =
        ResourceLocation.withDefaultNamespace("container/slot/smithing_template_netherite_upgrade");
    private static final List<ResourceLocation> EMPTY_SLOT_SMITHING_TEMPLATES =
        List.of(EMPTY_SLOT_SMITHING_TEMPLATE_ARMOR_TRIM, EMPTY_SLOT_SMITHING_TEMPLATE_NETHERITE_UPGRADE);
    private static final Component MISSING_SMITHING_TEMPLATE_TOOLTIP =
        Component.translatable("container.upgrade.missing_template_tooltip");
    private static final Vector3f ARMOR_STAND_TRANSLATION = new Vector3f();
    private static final Quaternionf ARMOR_STAND_ANGLE =
        (new Quaternionf()).rotationXYZ(0.43633232F, 0.0F, 3.1415927F);
    private static final ResourceLocation SPRITE = createIdentifier("pattern_grid/smithing_table");

    private final PatternGridContainerMenu menu;
    private final int leftPos;
    private final int topPos;
    private final int x;
    private final int y;
    private final CyclingSlotBackground templateIcon;
    private final CyclingSlotBackground baseIcon;
    private final CyclingSlotBackground additionalIcon;
    @Nullable
    private ArmorStand preview;

    private ItemStack result = ItemStack.EMPTY;

    SmithingTablePatternGridRenderer(final PatternGridContainerMenu menu,
                                     final int leftPos,
                                     final int topPos,
                                     final int x,
                                     final int y) {
        this.menu = menu;
        this.leftPos = leftPos;
        this.topPos = topPos;
        this.x = x;
        this.y = y;
        this.templateIcon = new CyclingSlotBackground(menu.getFirstSmithingTableSlotIndex());
        this.baseIcon = new CyclingSlotBackground(menu.getFirstSmithingTableSlotIndex() + 1);
        this.additionalIcon = new CyclingSlotBackground(menu.getFirstSmithingTableSlotIndex() + 2);
    }

    @Override
    public void addWidgets(final Consumer<AbstractWidget> widgets,
                           final Consumer<AbstractWidget> renderables) {
        final Level level = ClientPlatformUtil.getClientLevel();
        if (level == null) {
            return;
        }
        preview = new ArmorStand(level, 0.0, 0.0, 0.0);
        preview.setNoBasePlate(true);
        preview.setShowArms(true);
        preview.yBodyRot = 210.0F;
        preview.setXRot(25.0F);
        preview.yHeadRot = preview.getYRot();
        preview.yHeadRotO = preview.getYRot();
        result = menu.getSmithingTableResult().copy();
        updatePreview();
    }

    @Override
    public void tick() {
        final ItemStack currentResult = menu.getSmithingTableResult();
        if (!ItemStack.isSameItemSameComponents(currentResult, result)) {
            result = currentResult.copy();
            updatePreview();
        }
        final Optional<SmithingTemplateItem> templateItem = menu.getSmithingTableTemplateItem();
        templateIcon.tick(EMPTY_SLOT_SMITHING_TEMPLATES);
        baseIcon.tick(templateItem.map(SmithingTemplateItem::getBaseSlotEmptyIcons).orElse(List.of()));
        additionalIcon.tick(templateItem.map(SmithingTemplateItem::getAdditionalSlotEmptyIcons).orElse(List.of()));
    }

    @Override
    public int getClearButtonX() {
        return leftPos + 112;
    }

    @Override
    public int getClearButtonY() {
        return y + 26;
    }

    @Override
    public void renderBackground(final GuiGraphics graphics,
                                 final float partialTicks,
                                 final int mouseX,
                                 final int mouseY) {
        graphics.enableScissor(x, y, x + INSET_WIDTH, y + INSET_HEIGHT);
        graphics.blitSprite(RenderType::guiTextured, SPRITE, x + INSET_PADDING, y + 26, 98, 18);
        renderIcons(graphics, partialTicks);
        if (preview != null) {
            InventoryScreen.renderEntityInInventory(graphics, x + 128F, y + 52F, 25.0F, ARMOR_STAND_TRANSLATION,
                ARMOR_STAND_ANGLE, null, preview);
        }
        graphics.disableScissor();
    }

    private void renderIcons(final GuiGraphics graphics, final float partialTicks) {
        templateIcon.render(menu, graphics, partialTicks, leftPos, topPos);
        baseIcon.render(menu, graphics, partialTicks, leftPos, topPos);
        additionalIcon.render(menu, graphics, partialTicks, leftPos, topPos);
    }

    @Override
    public void renderTooltip(final Font font,
                              @Nullable final Slot hoveredSlot,
                              final GuiGraphics graphics,
                              final int mouseX,
                              final int mouseY) {
        if (hoveredSlot == null || hoveredSlot.hasItem()) {
            return;
        }
        final int firstSlotIndex = menu.getFirstSmithingTableSlotIndex();
        menu.getSmithingTableTemplateItem().ifPresentOrElse(template -> {
            if (hoveredSlot.index == firstSlotIndex + 1) {
                graphics.renderTooltip(font, split(font, template.getBaseSlotDescription()), mouseX, mouseY);
            } else if (hoveredSlot.index == firstSlotIndex + 2) {
                graphics.renderTooltip(font, split(font, template.getAdditionSlotDescription()), mouseX, mouseY);
            }
        }, () -> {
            if (hoveredSlot.index == firstSlotIndex) {
                graphics.renderTooltip(font, split(font, MISSING_SMITHING_TEMPLATE_TOOLTIP), mouseX, mouseY);
            }
        });
    }

    private static List<FormattedCharSequence> split(final Font font, final Component template) {
        return font.split(template, 115);
    }

    private void updatePreview() {
        if (preview == null) {
            return;
        }
        for (final EquipmentSlot slot : EquipmentSlot.values()) {
            preview.setItemSlot(slot, ItemStack.EMPTY);
        }
        if (result.isEmpty()) {
            return;
        }
        final Equippable equippable = result.get(DataComponents.EQUIPPABLE);
        preview.setItemSlot(equippable != null ? equippable.slot() : EquipmentSlot.OFFHAND, result.copy());
    }
}
