package com.nitrolit.cybermine.entity;

import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "cybermine")
public final class CyberwareDealerEvents {
    private CyberwareDealerEvents() { }

    @SubscribeEvent
    public static void onDealerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof EntityCyberwareDealer) {
            event.setCanceled(true);
        }
    }
}
