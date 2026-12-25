/*
 * Copyright 2025 Astryxion
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// Modified for Industrial Nexus: removed the @OnlyIn annotations, which NeoForge no longer acts on and warns about.
package ironfurnaces.gui;

import ironfurnaces.IronFurnaces;
import ironfurnaces.container.BlockWirelessEnergyHeaterContainer;
import ironfurnaces.util.StringHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Inventory;


public abstract class BlockWirelessEnergyHeaterScreenBase<T extends BlockWirelessEnergyHeaterContainer> extends AbstractContainerScreen<T> {

    public ResourceLocation GUI = ResourceLocation.fromNamespaceAndPath(IronFurnaces.MOD_ID, "textures/gui/heater.png");
    Inventory playerInv;
    Component name;
    int titleX;
    int titleY;

    public BlockWirelessEnergyHeaterScreenBase(T t, Inventory inv, Component name) {
        super(t, inv, name);
        playerInv = inv;
        this.name = name;
        this.titleX = 49; //this.getXSize() / 2 - this.minecraft.font.width(name.getString()) / 2
        this.titleY = 6;
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {


        graphics.drawString(font, this.playerInventoryTitle, 8, imageHeight - 94, -12566464, false);
        graphics.drawString(font, name, titleX, titleY, -12566464, false);

        int actualMouseX = mouseX - ((this.width - this.getXSize()) / 2);
        int actualMouseY = mouseY - ((this.height - this.getYSize()) / 2);
        if (actualMouseX >= 68 && actualMouseX <= 108 && actualMouseY >= 64 && actualMouseY <= 76) {
            int energy = ((BlockWirelessEnergyHeaterContainer) this.getMenu()).getEnergy();
            int capacity = ((BlockWirelessEnergyHeaterContainer) this.getMenu()).getMaxEnergy();
            graphics.setTooltipForNextFrame(this.font, Component.literal(StringHelper.displayEnergy(energy, capacity).get(0)), mouseX, mouseY);
        }

    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {

        super.renderBackground(graphics, mouseX, mouseY, partialTicks);

        int relX = (this.width - this.getXSize()) / 2;
        int relY = (this.height - this.getYSize()) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI, relX, relY, 0, 0, this.getXSize(), this.getYSize(), 256, 256);

        int i;
        i = ((BlockWirelessEnergyHeaterContainer) this.getMenu()).getEnergyScaled(42);
        graphics.blit(RenderPipelines.GUI_TEXTURED, GUI, getGuiLeft() + 67, getGuiTop() + 63, 176, 0, i + 1, 14, 256, 256);

    }

    // Minecraft 1.21.11 has a separate method for the background and does not draw the slot tooltip by itself.
    @Override
    protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        super.render(graphics, mouseX, mouseY, partialTicks);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
