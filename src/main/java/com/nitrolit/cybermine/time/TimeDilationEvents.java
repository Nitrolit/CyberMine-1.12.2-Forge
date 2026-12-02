package com.nitrolit.cybermine.time;

import com.nitrolit.cybermine.network.CyberwareNetwork;
import net.minecraft.entity.player.EntityPlayerMP;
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

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote
                || !(event.player instanceof EntityPlayerMP)) return;
        if (CyberwareNetwork.tickScriptRegeneration((EntityPlayerMP) event.player)) {
            CyberwareNetwork.sendPlayerSync((EntityPlayerMP) event.player);
        }
    }
}
