package com.nitrolit.cybermine.client.gui;

import com.nitrolit.cybermine.client.CyberwareClientState;
import com.nitrolit.cybermine.item.ModItems;
import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraft.client.gui.GuiScreen;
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
    private static final float IMPLANT_IMAGE_SCALE = 0.70F;
    private int selectedSection;
    private long sectionChangedAt;

    @Override public void initGui() {
        sectionChangedAt = System.currentTimeMillis();
        CyberwareNetwork.requestSync();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int panelWidth = Math.min(940, width - 24);
        int panelHeight = Math.min(600, height - 24);
        int left = (width - panelWidth) / 2;
        int top = (height - panelHeight) / 2;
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
            if (selectedSection == 0) drawStatistics(contentLeft, contentRight, top);
            else drawAbilities(contentLeft, contentRight, top);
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
        drawPanelCard(cardLeft, top + 70, cardRight, top + 250, 0xAA17212C);
        drawString(fontRenderer, "СОСТОЯНИЕ", cardLeft + 14, top + 84, YELLOW);
        drawString(fontRenderer, "Имплантов установлено: " + installedCount(), cardLeft + 14, top + 110, 0xFFE7EAF0);
        drawString(fontRenderer, "Скрипты: " + CyberwareClientState.getScripts() + " / 7", cardLeft + 14, top + 140, 0xFFE7EAF0);
        drawString(fontRenderer, "Физическое улучшение: " + (CyberwareClientState.getPhysicalUpgradeLevel() > 0 ? "уровень 1" : "не открыто"), cardLeft + 14, top + 170, MUTED);
        drawString(fontRenderer, "Прогресс: " + CyberwareClientState.getPhysicalUpgradeKills() + " / 10 убийств", cardLeft + 14, top + 192, MUTED);
    }

    private int installedCount() {
        int count = 0;
        for (int i = 0; i < CyberwareNetwork.SLOT_KEYS.length; i++) {
            if (!CyberwareClientState.getInstalledId(i).isEmpty()) count++;
        }
        return count;
    }

    private void drawStatRow(int left, int y, String label, String value) {
        drawString(fontRenderer, label, left + 14, y, MUTED);
        drawString(fontRenderer, value, left + 148, y, 0xFFE7EAF0);
        drawRect(left + 12, y + 16, left + 290, y + 17, 0x44374654);
    }

    private void drawImplants(int left, int right, int top, int height, int mouseX, int mouseY) {
        int availableWidth = right - left;
        // Scale down from the maximum fit so the full diagram is comfortably visible.
        float fitScale = Math.min(availableWidth / (float) IMAGE_WIDTH, height / (float) IMAGE_HEIGHT);
        float imageScale = fitScale * IMPLANT_IMAGE_SCALE;
        int imageWidth = Math.max(1, Math.round(IMAGE_WIDTH * imageScale));
        int imageHeight = Math.max(1, Math.round(IMAGE_HEIGHT * imageScale));
        int imageLeft = left + (availableWidth - imageWidth) / 2;
        int imageTop = top + (height - imageHeight) / 2;

        mc.getTextureManager().bindTexture(IMPLANT_BACKGROUND);
        drawModalRectWithCustomSizedTexture(imageLeft, imageTop, 0, 0,
                imageWidth, imageHeight, IMAGE_WIDTH, IMAGE_HEIGHT);
        drawInstalledImplant(imageLeft, imageTop, imageWidth, imageHeight, 1, 978, 176, mouseX, mouseY);
        drawInstalledImplant(imageLeft, imageTop, imageWidth, imageHeight, 2, 978, 337, mouseX, mouseY);
        drawInstalledImplant(imageLeft, imageTop, imageWidth, imageHeight, 3, 978, 456, mouseX, mouseY);
        drawInstalledImplant(imageLeft, imageTop, imageWidth, imageHeight, 0, 978, 576, mouseX, mouseY);
    }

    private void drawInstalledImplant(int left, int top, int width, int height, int slot,
                                      int imageX, int imageY, int mouseX, int mouseY) {
        String itemId = CyberwareClientState.getInstalledId(slot);
        if (itemId == null || itemId.isEmpty()) return;
        Item item = Item.REGISTRY.getObject(new ResourceLocation(itemId));
        if (item == null) return;
        int x = left + Math.round(imageX / (float) IMAGE_WIDTH * width);
        int y = top + Math.round(imageY / (float) IMAGE_HEIGHT * height);
        int cardWidth = Math.max(1, Math.round(76.0F / IMAGE_WIDTH * width));
        int cardHeight = Math.max(1, Math.round(76.0F / IMAGE_HEIGHT * height));
        ItemStack stack = new ItemStack(item);
        mc.getRenderItem().renderItemAndEffectIntoGUI(stack,
                x + (cardWidth - 16) / 2, y + (cardHeight - 16) / 2);
        if (mouseX >= x && mouseX < x + cardWidth && mouseY >= y && mouseY < y + cardHeight) {
            renderToolTip(stack, mouseX, mouseY);
        }
    }

    private void drawAbilities(int left, int right, int top) {
        drawString(fontRenderer, "АКТИВНЫЕ СПОСОБНОСТИ И УЛУЧШЕНИЯ", left + 12, top + 70, 0xFFE7EAF0);
        drawPanelCard(left + 12, top + 96, right - 12, top + 132, 0xAA17212C);
        drawString(fontRenderer, "Физическое улучшение: "
                        + (CyberwareClientState.getPhysicalUpgradeLevel() > 0 ? "разблокировано" : "не разблокировано"),
                left + 24, top + 110, YELLOW);

        int y = top + 150;
        drawPanelCard(left + 12, y, right - 12, y + 42, 0xAA17212C);
        drawString(fontRenderer, "Двойной прыжок", left + 24, y + 7, 0xFFE7EAF0);
        drawString(fontRenderer, CyberwareClientState.isDoubleJumpUsed()
                ? "Использован — восстановится после приземления"
                : "Готов — управление: повторное нажатие прыжка в воздухе", left + 24, y + 23, MUTED);
        y += 48;
        boolean hasSandevistan = false;
        for (int slot = 0; slot < CyberwareNetwork.SLOT_KEYS.length; slot++) {
            String id = CyberwareClientState.getInstalledId(slot);
            if (id.isEmpty()) continue;
            Item item = Item.REGISTRY.getObject(new ResourceLocation(id));
            if (item == null) continue;
            drawPanelCard(left + 12, y, right - 12, y + 42, 0xAA17212C);
            drawString(fontRenderer, new ItemStack(item).getDisplayName(), left + 24, y + 7, 0xFFE7EAF0);
            drawString(fontRenderer, abilityFor(id), left + 24, y + 23, MUTED);
            if (id.equals(idOf(ModItems.SANDEVISTAN_APOGEE))
                    || id.equals(idOf(ModItems.ZETATECH_SANDEVISTAN))
                    || id.equals(idOf(ModItems.MILITECH_SONG))) hasSandevistan = true;
            y += 48;
        }
        if (!hasSandevistan) {
            drawString(fontRenderer, "Установи сандевистан в слот ОС, чтобы открыть ускорение при беге.", left + 12, y + 8, MUTED);
        } else {
            drawString(fontRenderer, "Бонус ускорения действует только во время бега.", left + 12, y + 8, MUTED);
            drawString(fontRenderer, "Улучшение открывается после 10 убийств враждебных мобов.", left + 12, y + 24, MUTED);
            drawString(fontRenderer, "Прогресс: " + CyberwareClientState.getPhysicalUpgradeKills() + " / 10", left + 12, y + 40, YELLOW);
        }
    }

    private String abilityFor(String id) {
        int level = CyberwareClientState.getPhysicalUpgradeLevel();
        if (id.equals(idOf(ModItems.SANDEVISTAN_APOGEE))) return "Скорость III" + (level > 0 ? " → IV" : "") + " при беге; обновление 100 мс";
        if (id.equals(idOf(ModItems.ZETATECH_SANDEVISTAN))) return "Скорость II" + (level > 0 ? " → III" : "") + " при беге; обновление 300 мс";
        if (id.equals(idOf(ModItems.MILITECH_SONG))) return "Скорость III" + (level > 0 ? " → V" : "") + " при беге; обновление 400 мс";
        if (id.equals(idOf(ModItems.KEREZNIKOV))) return "Нервная система установлена; активные эффекты пока не настроены";
        if (slotForId(id) == 2) return "Имплант рук установлен; активные эффекты пока не настроены";
        if (slotForId(id) == 3) return "Кироси установлен; активные эффекты пока не настроены";
        return "Имплант установлен";
    }

    private int slotForId(String id) {
        Item item = Item.REGISTRY.getObject(new ResourceLocation(id));
        return item == null ? -1 : ModItems.getSlot(item);
    }

    private String idOf(Item item) {
        return item.getRegistryName() == null ? "" : item.getRegistryName().toString();
    }

    private void drawPanelCard(int left, int top, int right, int bottom, int color) {
        drawRect(left, top, right, bottom, color);
        drawRect(left, top, right, top + 1, 0x88FFC928);
        drawRect(left, bottom - 1, right, bottom, 0x55374654);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0) {
            int panelWidth = Math.min(940, width - 24);
            int panelHeight = Math.min(600, height - 24);
            int left = (width - panelWidth) / 2;
            int top = (height - panelHeight) / 2;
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

    @Override public boolean doesGuiPauseGame() { return false; }
}
