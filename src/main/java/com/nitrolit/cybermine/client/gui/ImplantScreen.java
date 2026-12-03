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
    private static final ResourceLocation IMPLANT_BACKGROUND =
            new ResourceLocation("cybermine", "textures/gui/implant_background.png");
    private static final int IMAGE_WIDTH = 1366;
    private static final int IMAGE_HEIGHT = 768;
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

        int panelWidth = Math.min(940, this.width - 24);
        int panelHeight = Math.min(600, this.height - 24);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sidebarWidth = Math.min(176, panelWidth / 3);
        int contentLeft = left + sidebarWidth + 18;
        int contentRight = left + panelWidth - 16;
        int contentWidth = contentRight - contentLeft;

        drawRect(left, top, left + panelWidth, top + panelHeight, 0xF00B1018);
        drawRect(left, top, left + sidebarWidth, top + panelHeight, 0xDD101720);
        drawRect(left + sidebarWidth - 1, top, left + sidebarWidth, top + panelHeight, 0x55374654);
        drawString(fontRenderer, "РАЗДЕЛЫ", left + 18, top + 24, YELLOW);

        for (int i = 0; i < SECTIONS.length; i++) {
            int itemTop = top + 48 + i * 42;
            boolean active = i == selectedSection;
            drawRect(left + 10, itemTop, left + sidebarWidth - 10, itemTop + 34,
                    active ? 0xFF302817 : 0xAA18212C);
            if (active) {
                drawRect(left + 10, itemTop, left + 13, itemTop + 34, YELLOW);
                drawRect(left + 13, itemTop + 33, left + sidebarWidth - 10, itemTop + 34, 0xFFFFA900);
            }
            drawString(fontRenderer, SECTIONS[i], left + 24, itemTop + 12,
                    active ? 0xFFFFFFFF : MUTED);
        }

        float progress = Math.min(1.0F, (System.currentTimeMillis() - sectionChangedAt) / 180.0F);
        float eased = 1.0F - (1.0F - progress) * (1.0F - progress);
        float scale = 0.98F + 0.02F * eased;
        int slide = Math.round((1.0F - eased) * 12.0F);
        net.minecraft.client.renderer.GlStateManager.pushMatrix();
        net.minecraft.client.renderer.GlStateManager.translate(contentLeft + contentWidth / 2.0F,
                top + panelHeight / 2.0F, 0.0F);
        net.minecraft.client.renderer.GlStateManager.scale(scale, scale, 1.0F);
        net.minecraft.client.renderer.GlStateManager.translate(-(contentLeft + contentWidth / 2.0F) + slide,
                -(top + panelHeight / 2.0F), 0.0F);

        if (selectedSection == 1) {
            drawImplants(contentLeft, contentRight, top + 8, panelHeight - 16, mouseX, mouseY);
        } else {
            drawString(fontRenderer, SECTIONS[selectedSection].toUpperCase(), contentLeft, top + 24, YELLOW);
            drawRect(contentLeft, top + 44, contentRight, top + 45, 0x88FFC928);
            if (selectedSection == 0) {
                drawStatistics(contentLeft, contentRight, top);
            } else {
                drawAbilities(contentLeft, contentRight, top);
            }
        }
        net.minecraft.client.renderer.GlStateManager.popMatrix();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawStatistics(int left, int right, int top) {
        if (mc.player == null) return;
        int y = top + 70;
        drawString(fontRenderer, "ПЕРСОНАЛЬНЫЕ ДАННЫЕ", left + 12, y, 0xFFE7EAF0);
        y += 26;
        drawStatRow(left, y, "Имя", mc.player.getName()); y += 24;
        drawStatRow(left, y, "Здоровье", String.format(java.util.Locale.ROOT, "%.1f / %.1f", mc.player.getHealth(), mc.player.getMaxHealth())); y += 24;
        drawStatRow(left, y, "Броня", Integer.toString(mc.player.getTotalArmorValue())); y += 24;
        drawStatRow(left, y, "Голод", mc.player.getFoodStats().getFoodLevel() + " / 20"); y += 24;
        drawStatRow(left, y, "Уровень опыта", Integer.toString(mc.player.experienceLevel)); y += 24;
        drawStatRow(left, y, "Координаты", String.format(java.util.Locale.ROOT, "%.0f, %.0f, %.0f", mc.player.posX, mc.player.posY, mc.player.posZ));

        int cardLeft = left + Math.max(310, (right - left) / 2);
        int cardRight = right - 12;
        drawPanelCard(cardLeft, top + 70, cardRight, top + 250);
        drawString(fontRenderer, "СОСТОЯНИЕ", cardLeft + 14, top + 84, YELLOW);
        drawString(fontRenderer, "Персонаж активен", cardLeft + 14, top + 110, 0xFFE7EAF0);
        drawString(fontRenderer, "Импланты влияют на развитие", cardLeft + 14, top + 134, MUTED);
        drawString(fontRenderer, "и характеристики персонажа.", cardLeft + 14, top + 150, MUTED);
        drawString(fontRenderer, "Скрипты: " + CyberwareClientState.getScripts() + " / 7", cardLeft + 14, top + 188, 0xFFE7EAF0);
        drawString(fontRenderer, "Восстановление: 1 за 10 сек.", cardLeft + 14, top + 210, MUTED);
    }

    private void drawStatRow(int left, int y, String label, String value) {
        drawString(fontRenderer, label, left + 14, y, MUTED);
        drawString(fontRenderer, value, left + 148, y, 0xFFE7EAF0);
        drawRect(left + 12, y + 16, left + 290, y + 17, 0x44374654);
    }

    private void drawImplants(int left, int right, int top, int height, int mouseX, int mouseY) {
        int width = right - left;
        mc.getTextureManager().bindTexture(IMPLANT_BACKGROUND);
        drawModalRectWithCustomSizedTexture(left, top, 0, 0, width, height, IMAGE_WIDTH, IMAGE_HEIGHT);

        // The illustration has four equipment groups on the right. Put each equipped
        // implant into the first card of its group; the unused cards stay as artwork.
        drawInstalledImplant(left, top, width, height, 1, 978, 176, mouseX, mouseY); // OS
        drawInstalledImplant(left, top, width, height, 2, 978, 337, mouseX, mouseY); // Arms
        drawInstalledImplant(left, top, width, height, 3, 978, 456, mouseX, mouseY); // Face
        drawInstalledImplant(left, top, width, height, 0, 978, 576, mouseX, mouseY); // Nervous system
    }

    private void drawInstalledImplant(int left, int top, int width, int height, int equipmentSlot,
                                      int imageX, int imageY, int mouseX, int mouseY) {
        String itemId = CyberwareClientState.getInstalledId(equipmentSlot);
        if (itemId == null || itemId.isEmpty()) return;
        Item item = Item.REGISTRY.getObject(new ResourceLocation(itemId));
        if (item == null) return;

        int x = left + Math.round((imageX / (float) IMAGE_WIDTH) * width);
        int y = top + Math.round((imageY / (float) IMAGE_HEIGHT) * height);
        // The artwork's gray card is roughly 76x76 source pixels.
        int cardWidth = Math.max(1, Math.round((76.0F / IMAGE_WIDTH) * width));
        int cardHeight = Math.max(1, Math.round((76.0F / IMAGE_HEIGHT) * height));
        int iconX = x + (cardWidth - 16) / 2;
        int iconY = y + (cardHeight - 16) / 2;
        ItemStack stack = new ItemStack(item);
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack, iconX, iconY);
        if (mouseX >= x && mouseX < x + cardWidth && mouseY >= y && mouseY < y + cardHeight) {
            renderToolTip(stack, mouseX, mouseY);
        }
    }

    private void drawAbilities(int left, int right, int top) {
        drawString(fontRenderer, "РАЗВИТИЕ СПОСОБНОСТЕЙ", left + 12, top + 70, 0xFFE7EAF0);
        drawPanelCard(left + 12, top + 96, right - 12, top + 172);
        drawString(fontRenderer, "Уровень способностей", left + 26, top + 112, MUTED);
        drawString(fontRenderer, "0", left + 26, top + 140, YELLOW);
        drawString(fontRenderer, "Опыт и уровень будут расти за убийства враждебных мобов.",
                left + 12, top + 194, 0xFFE7EAF0);
        drawString(fontRenderer, "Импланты смогут улучшать характеристики и давать способности.",
                left + 12, top + 218, MUTED);
        drawString(fontRenderer, "Заданий и квестов не предусмотрено.", left + 12, top + 250, MUTED);
    }

    private void drawPanelCard(int left, int top, int right, int bottom) {
        drawRect(left, top, right, bottom, 0xAA17212C);
        drawRect(left, top, right, top + 1, 0x88FFC928);
        drawRect(left, bottom - 1, right, bottom, 0x55374654);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            int panelWidth = Math.min(940, this.width - 24);
            int panelHeight = Math.min(600, this.height - 24);
            int left = (this.width - panelWidth) / 2;
            int top = (this.height - panelHeight) / 2;
            int sidebarWidth = Math.min(176, panelWidth / 3);
            for (int i = 0; i < SECTIONS.length; i++) {
                int itemTop = top + 48 + i * 42;
                if (mouseX >= left + 10 && mouseX < left + sidebarWidth - 10
                        && mouseY >= itemTop && mouseY < itemTop + 34 && selectedSection != i) {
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
