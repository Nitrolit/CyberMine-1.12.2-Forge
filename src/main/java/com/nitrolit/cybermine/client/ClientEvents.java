package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.client.gui.ImplantScreen;
import com.nitrolit.cybermine.proxy.ClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;

public class ClientEvents {
    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (ClientProxy.OPEN_MENU.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new ImplantScreen());
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.player == null || minecraft.currentScreen != null) {
            return;
        }

        int x = 8;
        int y = event.getResolution().getScaledHeight() / 2 - 14;
        Gui.drawRect(x - 4, y - 4, x + 76, y + 32, 0x990B1118);
        minecraft.fontRenderer.drawString("USB 1:", x, y, 0xFFB8C7D6);
        minecraft.fontRenderer.drawString("НЕТ", x + 44, y, 0xFFFF6B6B);
        minecraft.fontRenderer.drawString("USB 2:", x, y + 14, 0xFFB8C7D6);
        minecraft.fontRenderer.drawString("НЕТ", x + 44, y + 14, 0xFFFF6B6B);
    }
}
