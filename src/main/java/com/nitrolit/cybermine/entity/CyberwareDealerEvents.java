package com.nitrolit.cybermine.entity;

import com.nitrolit.cybermine.item.CyberwareDealerEgg;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "cybermine")
public final class CyberwareDealerEvents {
    private CyberwareDealerEvents() { }

    @SubscribeEvent
    public static void onDealerInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof EntityVillager
                && CyberwareDealerEgg.DEALER_NAME.equals(event.getTarget().getCustomNameTag())) {
            event.setCanceled(true);
        }
    }
}
