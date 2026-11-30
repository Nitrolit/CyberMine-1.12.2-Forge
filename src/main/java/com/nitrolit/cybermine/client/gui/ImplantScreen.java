package com.nitrolit.cybermine.client.gui;

import net.minecraft.client.gui.GuiScreen;

import java.io.IOException;

public class ImplantScreen extends GuiScreen {
    private static final String[] SECTIONS = {"Статистика", "Импланты", "Способности"};

    private int selectedSection;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        int panelWidth = Math.min(560, this.width - 24);
        int panelHeight = Math.min(340, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sidebarWidth = 142;

        drawRect(left, top, left + panelWidth, top + panelHeight, 0xEE10141D);
        drawRect(left, top, left + panelWidth, top + 32, 0xFF171F2B);
        drawRect(left + 1, top + 32, left + panelWidth - 1, top + 33, 0xFF20D6C7);
        drawString(this.fontRenderer, "CYBERMINE  /  ПЕРСОНАЖ", left + 14, top + 12, 0xFFFFFFFF);
        drawString(this.fontRenderer, "M — меню  /  ESC — закрыть", left + panelWidth - 155, top + 12, 0xFF99A8B8);

        drawRect(left + 1, top + 34, left + sidebarWidth, top + panelHeight - 1, 0xDD121923);
        drawString(this.fontRenderer, "РАЗДЕЛЫ", left + 14, top + 48, 0xFF20D6C7);

        for (int i = 0; i < SECTIONS.length; i++) {
            int buttonTop = top + 65 + i * 32;
            boolean selected = i == selectedSection;
            drawRect(left + 8, buttonTop, left + sidebarWidth - 8, buttonTop + 26,
                    selected ? 0xFF243442 : 0xAA1A222D);
            if (selected) {
                drawRect(left + 8, buttonTop, left + 11, buttonTop + 26, 0xFF20D6C7);
            }
            drawString(this.fontRenderer, SECTIONS[i], left + 20, buttonTop + 9,
                    selected ? 0xFFFFFFFF : 0xFFB4C0CC);
        }

        int contentLeft = left + sidebarWidth + 18;
        int contentRight = left + panelWidth - 14;
        drawString(this.fontRenderer, SECTIONS[selectedSection].toUpperCase(), contentLeft, top + 48, 0xFF20D6C7);
        drawRect(contentLeft, top + 66, contentRight, top + 67, 0x553B5365);
        drawString(this.fontRenderer, "Раздел пока пуст", contentLeft, top + 84, 0xFF9BA9B8);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            int panelWidth = Math.min(560, this.width - 24);
            int panelHeight = Math.min(340, this.height - 24);
            int left = (this.width - panelWidth) / 2;
            int top = (this.height - panelHeight) / 2;
            int sidebarWidth = 142;

            for (int i = 0; i < SECTIONS.length; i++) {
                int buttonTop = top + 65 + i * 32;
                if (mouseX >= left + 8 && mouseX < left + sidebarWidth - 8
                        && mouseY >= buttonTop && mouseY < buttonTop + 26) {
                    selectedSection = i;
                    break;
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
