package com.nitrolit.cybermine.client.gui;

import com.nitrolit.cybermine.item.ModItems;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.io.IOException;

public class ImplantScreen extends GuiScreen {
    private static final String[] SECTIONS = {"Статистика", "Импланты", "Способности"};
    private static final String[] CATEGORY_TABS = {"Нервная", "ОС", "Руки", "Лицо"};
    private static final String[] CATEGORY_TITLES = {
            "НЕРВНАЯ СИСТЕМА", "ОПЕРАЦИОННАЯ СИСТЕМА", "РУКИ", "ЛИЦО"
    };
    private static final Item[][] CYBERWARE = {
            {ModItems.KEREZNIKOV},
            {ModItems.SANDEVISTAN_APOGEE, ModItems.ZETATECH_SANDEVISTAN, ModItems.MILITECH_SONG},
            {ModItems.GORILLA_ARMS, ModItems.PROJECTILE_LAUNCH_SYSTEM, ModItems.MONOWIRE,
                    ModItems.MANTIS_BLADES_MAXTAC},
            {ModItems.KIROSHI_FATALIST, ModItems.KIROSHI_SEER, ModItems.KIROSHI_ORACLE}
    };

    private int selectedSection;
    private int selectedCategory;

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

        if (selectedSection == 1) {
            drawCyberware(mouseX, mouseY, contentLeft, contentRight, top);
        } else {
            drawString(this.fontRenderer, "Раздел пока пуст", contentLeft, top + 84, 0xFF9BA9B8);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawCyberware(int mouseX, int mouseY, int contentLeft, int contentRight, int top) {
        drawString(this.fontRenderer, "ЭКИПИРОВКА КИБЕРИМПЛАНТОВ", contentLeft, top + 74, 0xFFE5EAF0);

        int tabsTop = top + 94;
        int contentWidth = contentRight - contentLeft;
        int tabGap = 3;
        int tabWidth = (contentWidth - tabGap * (CATEGORY_TABS.length - 1)) / CATEGORY_TABS.length;
        for (int i = 0; i < CATEGORY_TABS.length; i++) {
            int tabLeft = contentLeft + i * (tabWidth + tabGap);
            boolean selected = i == selectedCategory;
            drawRect(tabLeft, tabsTop, tabLeft + tabWidth, tabsTop + 22,
                    selected ? 0xFF243442 : 0xAA1A222D);
            if (selected) {
                drawRect(tabLeft, tabsTop + 20, tabLeft + tabWidth, tabsTop + 22, 0xFF20D6C7);
            }
            int labelWidth = this.fontRenderer.getStringWidth(CATEGORY_TABS[i]);
            drawString(this.fontRenderer, CATEGORY_TABS[i], tabLeft + (tabWidth - labelWidth) / 2,
                    tabsTop + 7, selected ? 0xFFFFFFFF : 0xFFB4C0CC);
        }

        drawString(this.fontRenderer, CATEGORY_TITLES[selectedCategory], contentLeft, top + 124, 0xFF20D6C7);
        Item[] items = CYBERWARE[selectedCategory];
        int listTop = top + 141;
        for (int i = 0; i < items.length; i++) {
            int rowTop = listTop + i * 39;
            drawRect(contentLeft, rowTop, contentRight, rowTop + 34, 0xFF1A222D);
            ItemStack stack = new ItemStack(items[i]);
            this.mc.getRenderItem().renderItemAndEffectIntoGUI(stack, contentLeft + 7, rowTop + 8);
            drawString(this.fontRenderer, stack.getDisplayName(), contentLeft + 31, rowTop + 6, 0xFFE5EAF0);
            drawString(this.fontRenderer, "Киберимпланты", contentLeft + 31, rowTop + 19, 0xFF8493A2);

            if (mouseX >= contentLeft && mouseX < contentRight && mouseY >= rowTop && mouseY < rowTop + 34) {
                renderToolTip(stack, mouseX, mouseY);
            }
        }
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

            if (selectedSection == 1) {
                int contentLeft = left + sidebarWidth + 18;
                int contentWidth = left + panelWidth - 14 - contentLeft;
                int tabTop = top + 94;
                int tabGap = 3;
                int tabWidth = (contentWidth - tabGap * (CATEGORY_TABS.length - 1)) / CATEGORY_TABS.length;
                for (int i = 0; i < CATEGORY_TABS.length; i++) {
                    int tabLeft = contentLeft + i * (tabWidth + tabGap);
                    if (mouseX >= tabLeft && mouseX < tabLeft + tabWidth
                            && mouseY >= tabTop && mouseY < tabTop + 22) {
                        selectedCategory = i;
                        break;
                    }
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
