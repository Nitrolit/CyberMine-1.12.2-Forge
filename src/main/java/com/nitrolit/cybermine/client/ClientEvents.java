package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.client.gui.ImplantScreen;
import com.nitrolit.cybermine.proxy.ClientProxy;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;

public class ClientEvents {
    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        if (ClientProxy.OPEN_MENU.isPressed()) {
            Minecraft.getMinecraft().displayGuiScreen(new ImplantScreen());
        }
    }
}
