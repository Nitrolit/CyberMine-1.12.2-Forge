package com.nitrolit.cybermine.client.gui;

import com.nitrolit.cybermine.client.CyberwareClientState;
import com.nitrolit.cybermine.item.ModItems;
import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.io.IOException;

public class CyberwareDealerScreen extends GuiScreen {
    private static final Item[][] ITEMS = {
            {ModItems.KEREZNIKOV},
            {ModItems.SANDEVISTAN_APOGEE, ModItems.ZETATECH_SANDEVISTAN, ModItems.MILITECH_SONG},
            {ModItems.GORILLA_ARMS, ModItems.PROJECTILE_LAUNCH_SYSTEM, ModItems.MONOWIRE, ModItems.MANTIS_BLADES_MAXTAC},
            {ModItems.KIROSHI_FATALIST, ModItems.KIROSHI_SEER, ModItems.KIROSHI_ORACLE}
    };
    private static final String[] CATEGORIES = {"Нервная система", "ОС", "Руки", "Лицо"};
    private int category;
    private boolean removing;

    @Override public void initGui() { CyberwareNetwork.requestSync(); }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int left = (width - 360) / 2, top = (height - 280) / 2;
        drawRect(left, top, left + 360, top + 280, 0xF010141D);
        drawString(fontRenderer, "КИБЕРНЕТИЧЕСКИЙ ТОРГОВЕЦ", left + 12, top + 12, 0xFF20D6C7);
        drawString(fontRenderer, "Установить", left + 18, top + 34, removing ? 0xFFB4C0CC : 0xFFFFFFFF);
        drawString(fontRenderer, "Снять снаряжение", left + 105, top + 34, removing ? 0xFFFFFFFF : 0xFFB4C0CC);
        drawRect(left + 12, top + 52, left + 348, top + 53, 0x553B5365);

        if (removing) {
            for (int i = 0; i < CyberwareNetwork.SLOT_KEYS.length; i++) {
                int y = top + 66 + i * 42;
                drawRect(left + 12, y, left + 348, y + 36, 0xFF1A222D);
                drawString(fontRenderer, CyberwareNetwork.SLOT_LABELS[i], left + 20, y + 5, 0xFF20D6C7);
                drawString(fontRenderer, CyberwareClientState.getInstalledName(i), left + 20, y + 19, 0xFFE5EAF0);
            }
        } else {
            for (int i = 0; i < CATEGORIES.length; i++) {
                int x = left + 12 + i * 84;
                drawRect(x, top + 59, x + 80, top + 80, category == i ? 0xFF243442 : 0xAA1A222D);
                drawString(fontRenderer, CATEGORIES[i], x + 4, top + 66, 0xFFFFFFFF);
            }
            Item[] items = ITEMS[category];
            for (int i = 0; i < items.length; i++) {
                int y = top + 88 + i * 42;
                drawRect(left + 12, y, left + 348, y + 38, 0xFF1A222D);
                ItemStack stack = new ItemStack(items[i]);
                mc.getRenderItem().renderItemAndEffectIntoGUI(stack, left + 20, y + 10);
                drawString(fontRenderer, stack.getDisplayName(), left + 46, y + 7, 0xFFE5EAF0);
                drawString(fontRenderer, "Нажмите, чтобы установить", left + 46, y + 21, 0xFF8493A2);
            }
        }
        drawString(fontRenderer, "ESC — закрыть", left + 270, top + 262, 0xFF99A8B8);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button == 0) {
            int left = (width - 360) / 2, top = (height - 280) / 2;
            if (mouseY >= top + 30 && mouseY < top + 50) {
                removing = mouseX >= left + 100;
            } else if (removing) {
                for (int slot = 0; slot < CyberwareNetwork.SLOT_KEYS.length; slot++) {
                    int y = top + 66 + slot * 42;
                    if (mouseX >= left + 12 && mouseX < left + 348 && mouseY >= y && mouseY < y + 36
                            && !CyberwareClientState.getInstalledId(slot).isEmpty()) {
                        CyberwareNetwork.remove(slot);
                    }
                }
            } else if (mouseY >= top + 59 && mouseY < top + 81) {
                int clicked = (mouseX - left - 12) / 84;
                if (clicked >= 0 && clicked < CATEGORIES.length) category = clicked;
            } else {
                Item[] items = ITEMS[category];
                for (int i = 0; i < items.length; i++) {
                    int y = top + 88 + i * 42;
                    if (mouseX >= left + 12 && mouseX < left + 348 && mouseY >= y && mouseY < y + 38) {
                        CyberwareNetwork.equip(category, items[i]);
                    }
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) { mc.displayGuiScreen(null); return; }
        super.keyTyped(typedChar, keyCode);
    }
    @Override public boolean doesGuiPauseGame() { return false; }
}
