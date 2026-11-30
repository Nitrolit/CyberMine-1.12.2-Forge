package com.nitrolit.cybermine.client.gui;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.text.TextFormatting;
import org.lwjgl.input.Mouse;

import java.io.IOException;

public class ImplantScreen extends GuiScreen {
    private static final String[] IMPLANTS = {"Мозг", "Глаза", "Кожа", "Руки", "Ноги"};

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        int panelWidth = Math.min(560, this.width - 24);
        int panelHeight = Math.min(340, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        drawRect(left, top, left + panelWidth, top + panelHeight, 0xEE10141D);
        drawRect(left, top, left + panelWidth, top + 32, 0xFF171F2B);
        drawRect(left + 1, top + 32, left + panelWidth - 1, top + 33, 0xFF20D6C7);
        drawString(this.fontRenderer, "CYBERMINE  /  ПЕРСОНАЖ", left + 14, top + 12, 0xFFFFFF);
        drawString(this.fontRenderer, "ESC — закрыть", left + panelWidth - 91, top + 12, 0x99A8B8);

        int sidebarWidth = 142;
        drawRect(left + 1, top + 34, left + sidebarWidth, top + panelHeight - 1, 0xDD121923);
        drawString(this.fontRenderer, "РАЗДЕЛЫ", left + 14, top + 48, 0xFF20D6C7);
        drawRect(left + 8, top + 65, left + sidebarWidth - 8, top + 89, 0xFF243442);
        drawRect(left + 8, top + 65, left + 11, top + 89, 0xFF20D6C7);
        drawString(this.fontRenderer, "Персонаж", left + 20, top + 73, 0xFFFFFF);

        int contentLeft = left + sidebarWidth + 18;
        int contentRight = left + panelWidth - 14;
        drawString(this.fontRenderer, "ИМПЛАНТЫ", contentLeft, top + 48, 0xFF20D6C7);
        drawString(this.fontRenderer, "Установленные элементы", contentLeft, top + 62, 0xFF9BA9B8);

        int rowY = top + 83;
        for (int i = 0; i < IMPLANTS.length; i++) {
            int y = rowY + i * 39;
            drawRect(contentLeft, y, contentRight, y + 32, 0xFF1A222D);
            drawRect(contentLeft + 6, y + 5, contentLeft + 28, y + 27, 0xFF111720);
            drawRect(contentLeft + 6, y + 5, contentLeft + 28, y + 6, 0xFF3B5365);
            drawRect(contentLeft + 6, y + 26, contentLeft + 28, y + 27, 0xFF3B5365);
            drawString(this.fontRenderer, IMPLANTS[i], contentLeft + 36, y + 7, 0xFFE5EAF0);
            drawString(this.fontRenderer, "Пусто", contentLeft + 36, y + 18, 0xFF8493A2);
        }

        EntityPlayer player = this.mc.player;
        if (player != null) {
            int modelX = left + sidebarWidth + (panelWidth - sidebarWidth) / 2;
            int modelY = top + panelHeight - 20;
            GuiInventory.drawEntityOnScreen(modelX, modelY, 62,
                    modelX - mouseX, modelY - 30 - mouseY, player);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) {
            this.mc.displayGuiScreen(null);
            if (this.mc.currentScreen == null) {
                this.mc.setIngameFocus();
            }
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
