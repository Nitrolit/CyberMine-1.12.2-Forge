package com.nitrolit.cybermine.time;

import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class TimeDilationEvents {
    @SubscribeEvent
    public void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote
                || event.world.provider.getDimension() != 0) return;
        if (TimeDilationState.tickServer()) {
            CyberwareNetwork.broadcastTimeDilation();
        }
    }
}
