package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.client.gui.CyberwareDealerScreen;
import com.nitrolit.cybermine.entity.EntityCyberwareDealer;
import net.minecraft.client.Minecraft;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ClientDealerEvents {
    @SubscribeEvent
    public void onDealerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isRemote && event.getTarget() instanceof EntityCyberwareDealer) {
            event.setCanceled(true);
            Minecraft.getMinecraft().displayGuiScreen(new CyberwareDealerScreen());
        }
    }
}
