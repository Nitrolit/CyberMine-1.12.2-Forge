package com.nitrolit.cybermine.client;

import com.nitrolit.cybermine.client.gui.CyberwareDealerScreen;
import com.nitrolit.cybermine.item.CyberwareDealerEgg;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ClientDealerEvents {
    @SubscribeEvent
    public void onDealerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getWorld().isRemote && event.getTarget() instanceof EntityVillager
                && CyberwareDealerEgg.DEALER_NAME.equals(event.getTarget().getCustomNameTag())) {
            event.setCanceled(true);
            Minecraft.getMinecraft().displayGuiScreen(new CyberwareDealerScreen());
        }
    }
}
