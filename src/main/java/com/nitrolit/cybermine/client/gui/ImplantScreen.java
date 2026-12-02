package com.nitrolit.cybermine.client.gui;

import com.nitrolit.cybermine.client.CyberwareClientState;
import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

public class ImplantScreen extends GuiScreen {
    private static final String[] SECTIONS = {"Статистика", "Импланты", "Способности"};
    private static final int YELLOW = 0xFFFFC928;
    private static final int MUTED = 0xFF9BA8B7;
    private int selectedSection;
    private long sectionChangedAt;

    @Override
    public void initGui() {
        sectionChangedAt = System.currentTimeMillis();
        CyberwareNetwork.requestSync();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();

        int panelWidth = Math.min(760, this.width - 24);
        int panelHeight = Math.min(410, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sidebarWidth = 154;
        int contentLeft = left + sidebarWidth + 18;
        int contentRight = left + panelWidth - 16;
        int contentWidth = contentRight - contentLeft;

        drawRect(left, top, left + panelWidth, top + panelHeight, 0xF00B1018);
        drawRect(left, top, left + panelWidth, top + 39, 0xFF111A25);
        drawRect(left + 1, top + 38, left + panelWidth - 1, top + 40, 0xFFFFC928);
        drawString(fontRenderer, "CYBERMINE  /  ПЕРСОНАЖ", left + 16, top + 14, 0xFFFFFFFF);
        drawString(fontRenderer, "M — меню   /   ESC — закрыть", left + panelWidth - 178, top + 14, MUTED);

        drawRect(left + 1, top + 41, left + sidebarWidth, top + panelHeight - 1, 0xDD101720);
        drawString(fontRenderer, "РАЗДЕЛЫ", left + 16, top + 57, YELLOW);
        for (int i = 0; i < SECTIONS.length; i++) {
            int itemTop = top + 78 + i * 38;
            boolean active = i == selectedSection;
            drawRect(left + 9, itemTop, left + sidebarWidth - 9, itemTop + 30,
                    active ? 0xFF302817 : 0xAA18212C);
            if (active) {
                drawRect(left + 9, itemTop, left + 12, itemTop + 30, YELLOW);
                drawRect(left + 12, itemTop + 29, left + sidebarWidth - 9, itemTop + 30, 0xFFFFA900);
            }
            drawString(fontRenderer, SECTIONS[i], left + 22, itemTop + 11, active ? 0xFFFFFFFF : MUTED);
        }

        float progress = Math.min(1.0F, (System.currentTimeMillis() - sectionChangedAt) / 180.0F);
        float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
        float scale = 0.965F + 0.035F * eased;
        int slide = Math.round((1.0F - eased) * 18.0F);
        net.minecraft.client.renderer.GlStateManager.pushMatrix();
        net.minecraft.client.renderer.GlStateManager.translate(contentLeft + contentWidth / 2.0F,
                top + panelHeight / 2.0F, 0.0F);
        net.minecraft.client.renderer.GlStateManager.scale(scale, scale, 1.0F);
        net.minecraft.client.renderer.GlStateManager.translate(-(contentLeft + contentWidth / 2.0F) + slide,
                -(top + panelHeight / 2.0F), 0.0F);

        drawString(fontRenderer, SECTIONS[selectedSection].toUpperCase(), contentLeft, top + 57, YELLOW);
        drawRect(contentLeft, top + 75, contentRight, top + 76, 0x88FFC928);
        if (selectedSection == 0) {
            drawStatistics(contentLeft, contentRight, top);
        } else if (selectedSection == 1) {
            drawImplants(contentLeft, contentRight, top, mouseX, mouseY);
        } else {
            drawAbilities(contentLeft, contentRight, top);
        }
        net.minecraft.client.renderer.GlStateManager.popMatrix();

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawStatistics(int left, int right, int top) {
        if (mc.player == null) return;
        int y = top + 94;
        drawString(fontRenderer, "ПЕРСОНАЛЬНЫЕ ДАННЫЕ", left + 12, y, 0xFFE7EAF0);
        y += 24;
        drawStatRow(left, y, "Имя", mc.player.getName()); y += 22;
        drawStatRow(left, y, "Пол", "Не указано"); y += 22;
        drawStatRow(left, y, "Здоровье", String.format(java.util.Locale.ROOT, "%.1f / %.1f", mc.player.getHealth(), mc.player.getMaxHealth())); y += 22;
        drawStatRow(left, y, "Броня", Integer.toString(mc.player.getTotalArmorValue())); y += 22;
        drawStatRow(left, y, "Голод", mc.player.getFoodStats().getFoodLevel() + " / 20"); y += 22;
        drawStatRow(left, y, "Уровень опыта", Integer.toString(mc.player.experienceLevel)); y += 22;
        drawStatRow(left, y, "Координаты", String.format(java.util.Locale.ROOT, "%.0f, %.0f, %.0f", mc.player.posX, mc.player.posY, mc.player.posZ));

        int cardLeft = left + 300;
        int cardRight = right - 12;
        drawPanelCard(cardLeft, top + 94, cardRight, top + 242);
        drawString(fontRenderer, "СОСТОЯНИЕ", cardLeft + 14, top + 108, YELLOW);
        drawString(fontRenderer, "Персонаж активен", cardLeft + 14, top + 132, 0xFFE7EAF0);
        drawString(fontRenderer, "Импланты влияют на развитие", cardLeft + 14, top + 153, MUTED);
        drawString(fontRenderer, "и характеристики персонажа.", cardLeft + 14, top + 167, MUTED);
        drawString(fontRenderer, "Заданий нет — прогресс за убийства.", cardLeft + 14, top + 192, MUTED);
        drawString(fontRenderer, "Скрипты: " + CyberwareClientState.getScripts() + " / 7", cardLeft + 14, top + 215, 0xFFE7EAF0);
        drawString(fontRenderer, "Восстановление: 1 за 10 сек.", cardLeft + 14, top + 229, MUTED);
    }

    private void drawStatRow(int left, int y, String label, String value) {
        drawString(fontRenderer, label, left + 14, y, MUTED);
        drawString(fontRenderer, value, left + 148, y, 0xFFE7EAF0);
        drawRect(left + 12, y + 15, left + 276, y + 16, 0x44374654);
    }

    private void drawImplants(int left, int right, int top, int mouseX, int mouseY) {
        drawString(fontRenderer, "УСТАНОВЛЕННЫЕ ИМПЛАНТЫ", left + 12, top + 91, 0xFFE7EAF0);
        drawString(fontRenderer, "Пустые квадраты — свободные слоты", left + 12, top + 108, MUTED);

        int centerX = (left + right) / 2;
        int centerY = top + 237;
        if (mc.player != null) {
            GuiInventory.drawEntityOnScreen(centerX, centerY + 47, 42,
                    centerX - mouseX, centerY - mouseY, mc.player);
        }

        drawImplantSlot(centerX - 29, top + 122, 0, "ОС", mouseX, mouseY);
        drawImplantSlot(centerX - 137, top + 187, 2, "РУКИ", mouseX, mouseY);
        drawImplantSlot(centerX + 81, top + 187, 3, "ЛИЦО", mouseX, mouseY);
        drawImplantSlot(centerX - 29, top + 306, 1, "НЕРВНАЯ", mouseX, mouseY);
        drawString(fontRenderer, "Уровень имплантов: —", left + 12, top + 365, MUTED);
    }

    private void drawImplantSlot(int x, int y, int equipmentSlot, String label, int mouseX, int mouseY) {
        int size = 38;
        drawRect(x, y, x + size, y + size, 0xFF101720);
        drawRect(x, y, x + size, y + 2, YELLOW);
        drawRect(x, y + size - 2, x + size, y + size, YELLOW);
        drawRect(x, y, x + 2, y + size, YELLOW);
        drawRect(x + size - 2, y, x + size, y + size, YELLOW);

        String itemId = CyberwareClientState.getInstalledId(equipmentSlot);
        Item item = itemId.isEmpty() ? null : Item.REGISTRY.getObject(new ResourceLocation(itemId));
        if (item != null) {
            mc.getRenderItem().renderItemAndEffectIntoGUI(new ItemStack(item), x + 11, y + 11);
        } else {
            drawString(fontRenderer, "+", x + 14, y + 11, YELLOW);
        }
        drawString(fontRenderer, label, x - Math.max(0, (fontRenderer.getStringWidth(label) - size) / 2), y + size + 3, MUTED);
        if (mouseX >= x && mouseX < x + size && mouseY >= y && mouseY < y + size && item != null) {
            renderToolTip(new ItemStack(item), mouseX, mouseY);
        }
    }

    private void drawAbilities(int left, int right, int top) {
        drawString(fontRenderer, "РАЗВИТИЕ СПОСОБНОСТЕЙ", left + 12, top + 94, 0xFFE7EAF0);
        drawPanelCard(left + 12, top + 117, right - 12, top + 190);
        drawString(fontRenderer, "Уровень способностей", left + 26, top + 132, MUTED);
        drawString(fontRenderer, "0", left + 26, top + 153, YELLOW);
        drawString(fontRenderer, "Опыт и уровень будут расти за убийства враждебных мобов.",
                left + 12, top + 211, 0xFFE7EAF0);
        drawString(fontRenderer, "Импланты смогут давать способности и улучшать физические характеристики.",
                left + 12, top + 231, MUTED);
        drawString(fontRenderer, "Уровень имплантов будет повышать процент опыта за убийства.",
                left + 12, top + 251, MUTED);
        drawString(fontRenderer, "Заданий и квестов не предусмотрено.", left + 12, top + 278, MUTED);
    }

    private void drawPanelCard(int left, int top, int right, int bottom) {
        drawRect(left, top, right, bottom, 0xAA17212C);
        drawRect(left, top, right, top + 1, 0x88FFC928);
        drawRect(left, bottom - 1, right, bottom, 0x55374654);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            int panelWidth = Math.min(760, this.width - 24);
            int panelHeight = Math.min(410, this.height - 24);
            int left = (this.width - panelWidth) / 2;
            int top = (this.height - panelHeight) / 2;
            int sidebarWidth = 154;
            for (int i = 0; i < SECTIONS.length; i++) {
                int itemTop = top + 78 + i * 38;
                if (mouseX >= left + 9 && mouseX < left + sidebarWidth - 9
                        && mouseY >= itemTop && mouseY < itemTop + 30 && selectedSection != i) {
                    selectedSection = i;
                    sectionChangedAt = System.currentTimeMillis();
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
