package com.nitrolit.cybermine.client.gui;

import com.nitrolit.cybermine.client.CyberwareClientState;
import com.nitrolit.cybermine.item.ModItems;
import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

/** Ripperdoc menu: install and remove cyberware over the supplied anatomy diagram. */
public class CyberwareDealerScreen extends GuiScreen {
    private static final ResourceLocation BACKGROUND =
            new ResourceLocation("cybermine", "textures/gui/implant_background.png");
    private static final int SOURCE_WIDTH = 1366;
    private static final int SOURCE_HEIGHT = 768;
    private static final int[] SLOT_IMAGE_X = {978, 978, 978, 978};
    private static final int[] SLOT_IMAGE_Y = {576, 176, 337, 456};
    private static final String[] CATEGORIES = {"Нервная система", "ОС", "Руки", "Лицо"};
    private static final Item[][] ITEMS = {
            {ModItems.KEREZNIKOV},
            {ModItems.SANDEVISTAN_APOGEE, ModItems.ZETATECH_SANDEVISTAN, ModItems.MILITECH_SONG},
            {ModItems.GORILLA_ARMS, ModItems.PROJECTILE_LAUNCH_SYSTEM, ModItems.MONOWIRE, ModItems.MANTIS_BLADES_MAXTAC},
            {ModItems.KIROSHI_FATALIST, ModItems.KIROSHI_SEER, ModItems.KIROSHI_ORACLE}
    };

    private boolean removing;
    private int category = 1;
    private int imageLeft;
    private int imageTop;
    private int imageWidth;
    private int imageHeight;

    @Override
    public void initGui() {
        CyberwareNetwork.requestSync();
    }

    private int canvasWidth() { return Math.min(1000, width - 20); }
    private int canvasHeight() { return Math.min(562, height - 20); }
    private int canvasLeft() { return (width - canvasWidth()) / 2; }
    private int canvasTop() { return (height - canvasHeight()) / 2; }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        int canvasW = canvasWidth();
        int canvasH = canvasHeight();
        int canvasX = canvasLeft();
        int canvasY = canvasTop();

        // Preserve the artwork's aspect ratio and center it within the menu.
        float scale = Math.min(canvasW / (float) SOURCE_WIDTH, canvasH / (float) SOURCE_HEIGHT);
        imageWidth = Math.round(SOURCE_WIDTH * scale);
        imageHeight = Math.round(SOURCE_HEIGHT * scale);
        imageLeft = canvasX + (canvasW - imageWidth) / 2;
        imageTop = canvasY + (canvasH - imageHeight) / 2;
        mc.getTextureManager().bindTexture(BACKGROUND);
        drawModalRectWithCustomSizedTexture(imageLeft, imageTop, 0, 0,
                imageWidth, imageHeight, SOURCE_WIDTH, SOURCE_HEIGHT);

        // HUD strip and two requested modes.
        drawRect(imageLeft, imageTop, imageLeft + imageWidth, imageTop + Math.max(34, imageHeight / 12), 0xD908111D);
        drawString(fontRenderer, "RIPPERDOC  /  КИБЕРИМПЛАНТЫ", imageLeft + 14, imageTop + 10, 0xFFFFFFFF);
        int tabY = imageTop + 7;
        int tabWidth = Math.max(104, Math.round(imageWidth * 0.14F));
        int installX = imageLeft + imageWidth - tabWidth * 2 - 18;
        drawTab(installX, tabY, tabWidth, "Установка", !removing);
        drawTab(installX + tabWidth + 4, tabY, tabWidth, "Снятие", removing);

        drawCategoryPicker(mouseX, mouseY);
        drawEquipmentSlots(mouseX, mouseY);
        if (!removing) drawInstallChoices(mouseX, mouseY);

        drawString(fontRenderer, "ПКМ по риппердоку — открыть   |   ESC — закрыть",
                imageLeft + 12, imageTop + imageHeight - 14, 0xFFE0E7EF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawTab(int x, int y, int w, String title, boolean active) {
        int h = 22;
        drawRect(x, y, x + w, y + h, active ? 0xFF3A321C : 0xCC111B27);
        drawRect(x, y + h - 2, x + w, y + h, active ? 0xFFFFC928 : 0x66374654);
        drawCenteredString(fontRenderer, title, x + w / 2, y + 7, active ? 0xFFFFFFFF : 0xFF9BA8B7);
    }

    private void drawCategoryPicker(int mouseX, int mouseY) {
        int x = imageLeft + 14;
        int y = imageTop + Math.max(42, Math.round(imageHeight * 0.11F));
        int rowH = 25;
        int rowW = Math.max(160, Math.round(imageWidth * 0.21F));
        for (int i = 0; i < CATEGORIES.length; i++) {
            int rowY = y + i * (rowH + 5);
            boolean active = i == category;
            drawRect(x, rowY, x + rowW, rowY + rowH, active ? 0xE5332B18 : 0xC9101924);
            if (active) drawRect(x, rowY, x + 3, rowY + rowH, 0xFFFFC928);
            drawString(fontRenderer, CATEGORIES[i], x + 10, rowY + 8, active ? 0xFFFFFFFF : 0xFFB4C0CC);
            if (mouseX >= x && mouseX < x + rowW && mouseY >= rowY && mouseY < rowY + rowH) {
                drawRect(x, rowY, x + rowW, rowY + rowH, 0x3320D6C7);
            }
        }
    }

    private void drawEquipmentSlots(int mouseX, int mouseY) {
        for (int slot = 0; slot < CyberwareNetwork.SLOT_KEYS.length; slot++) {
            int x = imageLeft + Math.round(SLOT_IMAGE_X[slot] / (float) SOURCE_WIDTH * imageWidth);
            int y = imageTop + Math.round(SLOT_IMAGE_Y[slot] / (float) SOURCE_HEIGHT * imageHeight);
            int cardW = Math.max(26, Math.round(76.0F / SOURCE_WIDTH * imageWidth));
            int cardH = Math.max(26, Math.round(76.0F / SOURCE_HEIGHT * imageHeight));
            String installedId = CyberwareClientState.getInstalledId(slot);
            Item item = installedId == null || installedId.isEmpty()
                    ? null : Item.REGISTRY.getObject(new ResourceLocation(installedId));
            if (item != null) {
                ItemStack stack = new ItemStack(item);
                int iconX = x + (cardW - 16) / 2;
                int iconY = y + (cardH - 16) / 2;
                mc.getRenderItem().renderItemAndEffectIntoGUI(stack, iconX, iconY);
                if (removing) {
                    drawRect(x, y, x + cardW, y + cardH, 0x55480000);
                    if (mouseX >= x && mouseX < x + cardW && mouseY >= y && mouseY < y + cardH) {
                        renderToolTip(stack, mouseX, mouseY);
                    }
                }
            }
        }
    }

    private void drawInstallChoices(int mouseX, int mouseY) {
        int x = imageLeft + 14;
        int y = imageTop + Math.max(170, Math.round(imageHeight * 0.34F));
        int rowW = Math.max(180, Math.round(imageWidth * 0.25F));
        int rowH = 34;
        Item[] items = ITEMS[category];
        for (int i = 0; i < items.length; i++) {
            int rowY = y + i * (rowH + 4);
            drawRect(x, rowY, x + rowW, rowY + rowH, 0xE5101924);
            ItemStack stack = new ItemStack(items[i]);
            mc.getRenderItem().renderItemAndEffectIntoGUI(stack, x + 8, rowY + 9);
            drawString(fontRenderer, stack.getDisplayName(), x + 31, rowY + 5, 0xFFE5EAF0);
            drawString(fontRenderer, "Нажмите для установки", x + 31, rowY + 19, 0xFF9BA8B7);
            if (mouseX >= x && mouseX < x + rowW && mouseY >= rowY && mouseY < rowY + rowH) {
                drawRect(x, rowY, x + rowW, rowY + rowH, 0x3320D6C7);
            }
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (button == 0) {
            int tabWidth = Math.max(104, Math.round(imageWidth * 0.14F));
            int tabY = imageTop + 7;
            int installX = imageLeft + imageWidth - tabWidth * 2 - 18;
            if (mouseY >= tabY && mouseY < tabY + 22) {
                if (mouseX >= installX && mouseX < installX + tabWidth) removing = false;
                else if (mouseX >= installX + tabWidth + 4 && mouseX < installX + tabWidth * 2 + 4) removing = true;
            }

            int categoryX = imageLeft + 14;
            int categoryY = imageTop + Math.max(42, Math.round(imageHeight * 0.11F));
            int rowW = Math.max(160, Math.round(imageWidth * 0.21F));
            int rowH = 25;
            for (int i = 0; i < CATEGORIES.length; i++) {
                int rowY = categoryY + i * (rowH + 5);
                if (mouseX >= categoryX && mouseX < categoryX + rowW
                        && mouseY >= rowY && mouseY < rowY + rowH) category = i;
            }

            if (removing) {
                for (int slot = 0; slot < CyberwareNetwork.SLOT_KEYS.length; slot++) {
                    int x = imageLeft + Math.round(SLOT_IMAGE_X[slot] / (float) SOURCE_WIDTH * imageWidth);
                    int y = imageTop + Math.round(SLOT_IMAGE_Y[slot] / (float) SOURCE_HEIGHT * imageHeight);
                    int cardW = Math.max(26, Math.round(76.0F / SOURCE_WIDTH * imageWidth));
                    int cardH = Math.max(26, Math.round(76.0F / SOURCE_HEIGHT * imageHeight));
                    if (mouseX >= x && mouseX < x + cardW && mouseY >= y && mouseY < y + cardH
                            && !CyberwareClientState.getInstalledId(slot).isEmpty()) {
                        CyberwareNetwork.remove(slot);
                    }
                }
            } else {
                int x = imageLeft + 14;
                int y = imageTop + Math.max(170, Math.round(imageHeight * 0.34F));
                int rowW = Math.max(180, Math.round(imageWidth * 0.25F));
                int rowH = 34;
                Item[] items = ITEMS[category];
                for (int i = 0; i < items.length; i++) {
                    int rowY = y + i * (rowH + 4);
                    if (mouseX >= x && mouseX < x + rowW && mouseY >= rowY && mouseY < rowY + rowH) {
                        CyberwareNetwork.equip(category, items[i]);
                    }
                }
            }
        }
        super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == 1) { mc.displayGuiScreen(null); return; }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }
}
